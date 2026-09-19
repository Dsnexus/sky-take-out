package com.sky.controller.admin;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.result.Result;
import com.sky.service.AdminOrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("adminOrderController")
@RequestMapping("/admin/order")
@Slf4j
public class AdminOrderController {
    @Autowired
    private AdminOrderService adminOrderService;

    @GetMapping("/conditionSearch")
    public Result page(OrdersPageQueryDTO ordersPageQueryDTO) {
        log.info("接收到前端发送的分页请求{}", ordersPageQueryDTO);
        return Result.success(adminOrderService.page(ordersPageQueryDTO));
    }

//查看各个订单的数量
    @GetMapping("/statistics")
    public Result statistics() {

        OrderStatisticsVO statistics = adminOrderService.statistics();
        log.info("各个状态的订单数量统计{}" ,statistics);

        return Result.success(statistics);
    }
//取消订单
@PutMapping("/cancel")
public Result cancel(@RequestBody OrdersCancelDTO ordersCancelDTO) {

    adminOrderService.cancel(ordersCancelDTO);
    log.info("取消订单原因{}" ,ordersCancelDTO);

    return Result.success();
}
    //拒单
    @PutMapping("/rejection")
    public Result rejection(@RequestBody OrdersRejectionDTO ordersRejectionDTO) {

        adminOrderService.rejection(ordersRejectionDTO);
        log.info("取消订单原因{}" ,ordersRejectionDTO);

        return Result.success();
    }
//查看订单信息
@GetMapping ("/details/{id}")
public Result selectById(@PathVariable Long id   ) {

    OrderVO orderVO = adminOrderService.selectById(id);
    log.info("查看订单信息{}" ,id);

    return Result.success(orderVO);
}


//接单
    @PutMapping ("/confirm")
    public Result confirm(@RequestBody OrdersConfirmDTO ordersConfirmDTO) {

         adminOrderService.confirm(ordersConfirmDTO);
        log.info("接单{}" ,ordersConfirmDTO);

        return Result.success( );
    }

    //派送
    @PutMapping ("delivery/{id}")
    public Result delivery(@PathVariable Long id  ) {

        adminOrderService.delivery(id);

        return Result.success( );
    }


    //完成订单
    @PutMapping ("/complete/{id}")
    public Result complete(@PathVariable Long id  ) {

        adminOrderService.complete(id);

        return Result.success( );
    }
}
