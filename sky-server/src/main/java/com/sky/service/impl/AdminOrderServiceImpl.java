package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.result.PageResult;
import com.sky.service.AdminOrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminOrderServiceImpl implements AdminOrderService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Override
    public PageResult page(OrdersPageQueryDTO ordersPageQueryDTO) {
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        Page<Orders> page = orderMapper.page(ordersPageQueryDTO);
        Long total = page.getTotal();
        List<Orders> records = page.getResult();
        return new PageResult(total, records);
    }

    //查询各个订单状态
    @Override
    public OrderStatisticsVO statistics() {
        OrderStatisticsVO vo = orderMapper.statistics();

        return vo;
    }

    //取消订单
    @Override
    public void cancel(OrdersCancelDTO ordersCancelDTO) {
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersCancelDTO, orders);
        orders.setCancelTime(LocalDateTime.now());
        orders.setStatus(Orders.CANCELLED);
        orderMapper.cancel(orders);
    }

    //拒单
    @Override
    public void rejection(OrdersRejectionDTO ordersRejectionDTO) {
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersRejectionDTO, orders);
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelTime(LocalDateTime.now());
        orderMapper.rejection(orders);
    }

    //查看订单信息
    @Override
    public OrderVO selectById(Long id) {
        Orders orders = orderMapper.selectById(id);
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);
        List<OrderDetail> orderDetails = orderDetailMapper.selectById(id);
        orderVO.setOrderDetailList(orderDetails);          // 设置菜品列表

        StringBuilder sb = new StringBuilder();

        for (OrderDetail orderDetail : orderDetails) {
            sb.append(orderDetail.getName()).append("*" + orderDetail.getNumber()).append("、");
        }
 if(sb.length()>0){
     sb.deleteCharAt(sb.length()-1);
 }
        orderVO.setOrderDishes(sb.toString());

 return orderVO;
    }
//接单
    @Override
    public void confirm(OrdersConfirmDTO ordersConfirmDTO) {
        ordersConfirmDTO.setStatus(Orders.CONFIRMED);
        orderMapper.confirm(ordersConfirmDTO);


    }

    @Override
    public void delivery(Long id) {
        Integer deliveryInProgress = Orders.DELIVERY_IN_PROGRESS;
        orderMapper.delivery(id,deliveryInProgress);

    }

    @Override
    public void complete(Long id) {
        Orders orders = new Orders();
        orders.setDeliveryTime(LocalDateTime.now());
        orders.setId(id);
        orders.setStatus(Orders.COMPLETED);
        orderMapper.complete(orders);


    }

}
