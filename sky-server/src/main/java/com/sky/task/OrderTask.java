package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;


    //处理用户超时未支付
    @Scheduled(cron = "0 * * * * ?")
    public void orderUnPayment() {
        LocalDateTime dateTime=LocalDateTime.now().plusMinutes(-15);
        List<Orders> orders = orderMapper.ByOrderStatus(Orders.PENDING_PAYMENT, dateTime);
        if(orders!=null&&orders.size()>0) {
            for (Orders order : orders) {
                order.setStatus(Orders.CANCELLED);
                order.setCancelTime(LocalDateTime.now());
                order.setCancelReason("订单超时未支付");
                orderMapper.update(order);
            }
        }
        log.info("已经处理用户超时未支付订单{}",orders.size());

    }

    //处理长时间派送中使其已完成
  @Scheduled(cron = "0 0 1 * * ?")
    public void orderDelviy() {

        LocalDateTime dateTime=LocalDateTime.now().plusMinutes(-60);
        List<Orders> orders = orderMapper.ByOrderStatus(Orders.DELIVERY_IN_PROGRESS, dateTime);
        if(orders!=null&&orders.size()>0) {
            for (Orders order : orders) {
                order.setStatus(Orders.COMPLETED);
                order.setDeliveryTime(LocalDateTime.now());
                orderMapper.update(order);
            }
        }
      log.info("已经处理长时间派送中使其已完成订单{}",orders.size());
    }


}
