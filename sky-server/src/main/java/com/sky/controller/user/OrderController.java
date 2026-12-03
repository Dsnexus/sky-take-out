package com.sky.controller.user;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController("userOrderController")
@RequestMapping("/user/order")
@Slf4j
@Validated
public class OrderController {
    @Autowired
    private OrderService orderService;

    @PostMapping("/submit")
    public Result<OrderSubmitVO> submit(@Valid @RequestBody OrdersSubmitDTO ordersSubmitDTO) {
        log.info("用户提交订单{}", ordersSubmitDTO);
        OrderSubmitVO vo = orderService.submit(ordersSubmitDTO);
        return Result.success(vo);
    }

    @PutMapping("/payment")
    public Result payment(@RequestBody OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        log.info("用户支付订单{}", ordersPaymentDTO);
        OrderPaymentVO payment = orderService.payment(ordersPaymentDTO);
        return Result.success(payment);
    }
 //查看历史订单
 @GetMapping("/historyOrders")
 public Result historyOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
     PageResult pageResult = orderService.historyOrders(ordersPageQueryDTO);
     return Result.success(pageResult);
 }


    //查看历史订单详情
    @GetMapping("/orderDetail/{id}")
    public Result orderDetail( @PathVariable Long id) {
        OrderVO orderVO = orderService.orderDetail(id);
        return Result.success(orderVO);
    }

    //催单
    @GetMapping("/reminder/{id}")
    public Result reminder(@PathVariable Long id ) {
        log.info("催单{}", id);
        Integer reminder = orderService.reminder(id);
        return Result.success(reminder);
    }
  //再来一单
    @PostMapping("/repetition/{id}")
    public Result repetition(@PathVariable Long id ) {
        log.info("再来一单{}", id);
        orderService.repetition(id);
        return Result.success();
    }
    //取消订单
    @PutMapping("/cancel/{id}")
    public Result cancel(@PathVariable Long id ) {
        log.info("再来一单{}", id);
        orderService.cancel(id);
        return Result.success();
    }

}
