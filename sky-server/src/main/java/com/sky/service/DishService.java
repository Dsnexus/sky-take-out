package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;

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
     * piliangsahnchu ids
     * @param ids
     */
    void deleteByIds(List<Long> ids);
}
