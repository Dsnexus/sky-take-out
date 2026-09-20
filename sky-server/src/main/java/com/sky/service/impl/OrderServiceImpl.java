package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    /**
     * 模拟支付成功
     */
    @Override
    public void payment(OrdersPaymentDTO ordersPaymentDTO) {
        // 1. 根据订单号查询订单
        Long userId = BaseContext.getCurrentId();
        Orders orders = orderMapper.getByOrderNumber(ordersPaymentDTO.getOrderNumber(), userId);
        if (orders == null) {
            throw new OrderBusinessException("订单不存在");
        }

        // 2. 模拟支付成功：更新订单状态
        Orders update = new Orders();
        update.setNumber(orders.getNumber());
        update.setPayStatus(Orders.PAID);            // 1 已支付
        update.setStatus(Orders.TO_BE_CONFIRMED);   // 2 待接单
        update.setCheckoutTime(LocalDateTime.now()); // 结账时间
        orderMapper.updatePayStatus(update);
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
