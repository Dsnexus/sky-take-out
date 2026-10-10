package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.*;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import com.sky.websocket.WebSocketServer;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private WeChatPayUtil weChatPayUtil;
    @Autowired
    private UserMapper userMapper;
    @Autowired
private WebSocketServer webSocketServer;

    private Orders orders;
    @Transactional
    @Override
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        AddressBook query = new AddressBook();
        query.setId(ordersSubmitDTO.getAddressBookId());
        AddressBook addressBook = addressBookMapper.list(query).get(0);
        if (addressBook == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        Long userId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCartlist = shoppingCartMapper.list(shoppingCart);
        if (shoppingCartlist == null || shoppingCartlist.size() == 0) {
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setUserId(userId);
        //拼接完整地址：省+市+区+详细地址
        orders.setAddress(addressBook.getProvinceName() + addressBook.getCityName() + addressBook.getDistrictName() + addressBook.getDetail());
        this.orders=orders;
        orderMapper.insert(orders);

        List<OrderDetail> orderDetailsList = new ArrayList<>();

        for (ShoppingCart cart : shoppingCartlist) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart, orderDetail);
            orderDetail.setOrderId(orders.getId());
            orderDetailsList.add(orderDetail);

        }
        orderDetailMapper.insertBatch(orderDetailsList);


        shoppingCartMapper.delete(userId);
        OrderSubmitVO orderSubmitVO = OrderSubmitVO.builder()
                .id(orders.getId())
                .orderTime(orders.getOrderTime())
                .orderNumber(orders.getNumber())
                .orderAmount(orders.getAmount())
                .build();
        return orderSubmitVO;
    }

//    /**
//     * 模拟支付成功
//     */
//    @Override
//    public void payment(OrdersPaymentDTO ordersPaymentDTO) {
//        // 1. 根据订单号查询订单
//        Long userId = BaseContext.getCurrentId();
//        Orders orders = orderMapper.getByOrderNumber(ordersPaymentDTO.getOrderNumber(), userId);
//        if (orders == null) {
//            throw new OrderBusinessException("订单不存在");
//        }
//
//        // 2. 模拟支付成功：更新订单状态
//        Orders update = new Orders();
//        update.setNumber(orders.getNumber());
//        update.setPayStatus(Orders.PAID);            // 1 已支付
//        update.setStatus(Orders.TO_BE_CONFIRMED);   // 2 待接单
//        update.setCheckoutTime(LocalDateTime.now()); // 结账时间
//        orderMapper.updatePayStatus(update);
//    }

    /**
     /**
     * 订单支付
     * @param ordersPaymentDTO
     * @return
     */
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        // 当前登录用户id
        Long userId = BaseContext.getCurrentId();
        User user = userMapper.getById(userId);
        
        // 根据订单号从数据库查订单，不要用 this.orders
        Orders orders = orderMapper.getByOrderNumber(ordersPaymentDTO.getOrderNumber(), userId);
        if (orders == null) {
            throw new OrderBusinessException("订单不存在");
        }
        
/*        //调用微信支付接口，生成预支付交易单
        JSONObject jsonObject = weChatPayUtil.pay(
                ordersPaymentDTO.getOrderNumber(), //商户订单号
                new BigDecimal(0.01), //支付金额，单位 元
                "苍穹外卖订单", //商品描述
                user.getOpenid() //微信用户的openid
        );

        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
            throw new OrderBusinessException("该订单已支付");
        }
*/
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code","ORDERPAID");
        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
        vo.setPackageStr(jsonObject.getString("package"));
        Integer OrderPaidStatus = Orders.PAID;//支付状态，已支付
        Integer OrderStatus = Orders.TO_BE_CONFIRMED;  //订单状态，待接单
        LocalDateTime check_out_time = LocalDateTime.now();//更新支付时间
        orderMapper.updateStatus(OrderStatus, OrderPaidStatus, check_out_time, orders.getId());
        Orders orders1 = orderMapper.selectById(orders.getId());
        Map map=new HashMap();
        map.put("type", 1);
        map.put("orderId", orders.getId());
        map.put("content","订单号为："+orders1.getNumber());
        String json = JSON.toJSONString(map);

        webSocketServer.sendToAllClient(json);
        return vo;
    }



    /**
     * 支付成功，修改订单状态
     *
     * @param outTradeNo
     */
    public void paySuccess(String outTradeNo) {

        // 根据订单号查询订单
        Orders ordersDB = orderMapper.getByNumber(outTradeNo);

        // 根据订单id更新订单的状态、支付方式、支付状态、结账时间
        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

        orderMapper.update(orders);

    }









    @Override
    public PageResult historyOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        List<Orders> orders = orderMapper.historyOrders(ordersPageQueryDTO);
        Page<Orders> page = (Page<Orders>) orders;
        long total = page.getTotal();
        List<Orders> result = page.getResult();

        ArrayList<OrderVO> orderVOList = new ArrayList<>();

        for (Orders orders1 : result) {
            OrderVO vo = new OrderVO();
            BeanUtils.copyProperties(orders1, vo);

            List<OrderDetail> orderDetails = orderDetailMapper.selectById(orders1.getId());
            vo.setOrderDetailList(orderDetails);


            orderVOList.add(vo);
        }

        return new PageResult(total, orderVOList);
    }

    @Override
    public OrderVO orderDetail(Long id) {
        Long userId = BaseContext.getCurrentId();

        // 根据 id + 用户 id 查订单
        Orders orders = orderMapper.selectByOrder(id, userId);

        // 判断订单是否存在
        if (orders == null) {
            throw new OrderBusinessException("订单不存在");
        }

        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(orders, vo);

        // 查菜品列表
        List<OrderDetail> orderDetails = orderDetailMapper.selectById(orders.getId());
        vo.setOrderDetailList(orderDetails);

        return vo;
    }

    //催单不需要写逻辑
    @Override
    public Integer reminder(Long id) {
        Long userId = BaseContext.getCurrentId();
        Orders orders = orderMapper.selectByOrder(id, userId);
        Integer status = orders.getStatus();
        if(status==2){
Map map=new HashMap();
map.put("type", 2);
map.put("orderId", orders.getId());
map.put("content", "订单号："+orders.getNumber());

            String jsonString = JSON.toJSONString(map);
            webSocketServer.sendToAllClient(jsonString);
        }
        return status;
    }

    //再来一单
    @Override
    public void repetition(Long id) {
        Long userId = BaseContext.getCurrentId();
        List<OrderDetail> orderDetails = orderDetailMapper.selectByUserId(id);
        System.out.println("查出来的菜品数量：" + orderDetails.size());
        shoppingCartMapper.delete(userId);
        List<ShoppingCart> shoppingCartList = new ArrayList<>();
        for (OrderDetail orderDetail : orderDetails) {
            ShoppingCart shoppingCart = new ShoppingCart();
            shoppingCart.setUserId(userId);
            shoppingCart.setNumber(orderDetail.getNumber());
            shoppingCart.setImage(orderDetail.getImage());
            shoppingCart.setAmount(orderDetail.getAmount());
            shoppingCart.setDishId(orderDetail.getDishId());
            shoppingCart.setSetmealId(orderDetail.getSetmealId());
            shoppingCart.setDishFlavor(orderDetail.getDishFlavor());
            shoppingCart.setName(orderDetail.getName());
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartList.add(shoppingCart);
        }
        System.out.println("要插入的购物车数量：" + shoppingCartList.size());
        shoppingCartMapper.insertBatch(shoppingCartList);

    }

    /**
     * 取消订单
     * @param id
     */
    @Override
    public void cancel(Long id) {
        Long userId = BaseContext.getCurrentId();
        Orders orders = new Orders();
        orders.setUserId(userId);
        orders.setId(id);
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelTime(LocalDateTime.now());
        orderMapper.cancelUserId(orders);
    }
}
