package com.sky.mapper;


import com.github.pagehelper.Page;
import com.sky.annotion.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import io.swagger.models.auth.In;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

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
}
