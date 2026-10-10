package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.SalesTop10ReportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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

    List<Orders> historyOrders(OrdersPageQueryDTO ordersPageQueryDTO);

    @Select("select * from orders where id = #{id} and user_id = #{userId}")
    Orders selectByOrder(@Param("id") Long id, @Param("userId") Long userId);
@Update("update orders set status=#{status}, Cancel_time=#{cancelTime}  where id=#{id} and user_id=#{userId} ")
    void cancelUserId(Orders orders);

    void update(Orders orders);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);


    @Update("update orders set status = #{orderStatus},pay_status = #{orderPaidStatus} ,checkout_time = #{check_out_time} where id = #{id}")
    void updateStatus(Integer orderStatus, Integer orderPaidStatus, LocalDateTime check_out_time, Long id);

    @Select("select * from orders where status=#{unPaid} and order_time<#{dateTime}")
    List<Orders> ByOrderStatus(Integer unPaid, LocalDateTime dateTime);

    Double sumByMap(Map map);


    Integer getTotalOrderCount(Map map);

    List<GoodsSalesDTO>  getSalesTop10(Map map);

    Integer countByMap(Map map);
}
