package com.sky.mapper;

import com.sky.annotion.AutoFill;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {
    /**
     * 添加口味数据
     * @param flavors
     */
    void insertBatch(List<DishFlavor> flavors);


    void deleByDisIds(List<Long> dishIds);

    @Select("select  * from dish_flavor where dish_id=#{dishId}")
    List<DishFlavor> dishById(Long dishId);

    /**
     * 根据菜品id查询口味
     * @param dishId
     * @return
     */
    @Select("select * from dish_flavor where dish_id = #{dishId}")
    List<DishFlavor> getByDishId(Long dishId);
}
