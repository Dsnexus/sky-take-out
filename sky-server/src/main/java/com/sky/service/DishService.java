package com.sky.service;

import com.sky.annotion.AutoFill;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface DishService {


    /**
     * 分页查询
     * @param dishPageQueryDTO
     */
    PageResult  page(DishPageQueryDTO dishPageQueryDTO);


    /**
     * 添加操作
     * @param dishDTO
     */
    void save(DishDTO dishDTO);


    /**
     * 批量删除 ids
     * @param ids
     */
    void deleteByIds(List<Long> ids);


    /**
     * 根据id查询菜品详情
     * @param id
     */
    DishVO dishById(Long id);

    /**
     * 修改菜品
     * @param dishDTO
     */
    void updateDish(DishDTO dishDTO);


    void updateStatus(Long id, Integer status);

    List<Dish> listById(Integer catoryId);

    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    List<DishVO> listWithFlavor(Dish dish);
}
