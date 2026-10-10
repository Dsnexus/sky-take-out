package com.sky.mapper;


import com.github.pagehelper.Page;
import com.sky.annotion.AutoFill;
import com.sky.context.BaseContext;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface DishMapper {

    @Select("select count(*) from dish where category_id=#{id}")
    Integer selectbyId(Long id);

    Page<DishVO> page(DishPageQueryDTO dishPageQueryDTO);



    /**
     * 插入菜品数据
     * @param dish
     */
    @AutoFill(value= OperationType.INSERT)
    void insert(Dish dish);

//根据id查菜品
    Dish getById(Long id);




    /**
     * 根据主键删除菜品
     * @param dishId
     */
    @Delete("delete  from dish_flavor where dish_id=#{dishId}")
    void deleteById(Long dishId);
//批量删除id
    void deleteByIds(List<Long> ids);
/*
       根据菜品id查详情
 */
    @Select("select * from dish where id=#{id}")
    Dish dishById(Long id);

    /**
     * 修改菜品
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Dish dish);

    List<Dish> listById(Integer catoryId);

    /**
     * 根据条件查询菜品（用户端）
     * @param dish
     * @return
     */
    List<Dish> list(Dish dish);




    Integer countByMap(Map map);
}
