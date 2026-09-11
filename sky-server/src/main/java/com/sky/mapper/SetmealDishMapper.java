package com.sky.mapper;

import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealDishMapper {

//根据菜品id查询套餐id
    List<Long> getSetmealIdsByDishIds(List<Long> ids);

    void save(List<SetmealDish> setmealDishes);



    //查询改套餐下关联的菜品
    @Select("select * from setmeal_dish where   setmeal_id=#{id}" )
    List<SetmealDish> setmealDishById(Long id);

    @Delete("delete  from setmeal_dish where  setmeal_id=#{setmealId}")
    void delSetmealDishById(Long setmealId);

    void delSetmealDishByIds(List<Long> ids);
}
