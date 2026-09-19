package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import com.sky.vo.OrderStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface OrderMapper {
    void insert(Orders orders);

    //根据订单号查询订单
    Orders getByOrderNumber(@Param("orderNumber") String orderNumber, @Param("userId") Long userId);

    //更新订单支付状态（模拟支付成功）
    void updatePayStatus(Orders orders);

    //管理端订单分页查询
    Page<Orders> page(OrdersPageQueryDTO ordersPageQueryDTO);


    @Select("select sum(case when status = 2 then 1 else 0 end) as toBeConfirmed, " +
            "sum(case when status = 3 then 1 else 0 end) as confirmed, " +
            "sum(case when status = 4 then 1 else 0 end) as deliveryInProgress " +
            "from orders")
    OrderStatisticsVO statistics();


    @Update("update orders set cancel_reason=#{cancelReason} , status=#{status} , cancel_time=#{cancelTime} where id=#{id}")
    void cancel(Orders orders);

    @Update("update orders set rejection_reason=#{rejectionReason} , status=#{status} , cancel_time=#{cancelTime} where id=#{id}")
    void rejection(Orders orders);

    @Select("select * from orders where id=#{id}")
    Orders selectById(Long id);

    @Update("update orders set status=#{status} where id=#{id}")
    void confirm(OrdersConfirmDTO ordersConfirmDTO);

    @Update("update orders set status=#{deliveryInProgress} where id=#{id}")
    void delivery(@Param("id") Long id, @Param("deliveryInProgress") Integer deliveryInProgress);

    @Update("update orders set status=#{status},delivery_time=#{deliveryTime} where id=#{id}")
    void complete(Orders orders);
}
