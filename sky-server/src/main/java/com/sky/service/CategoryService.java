package com.sky.service;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import org.springframework.stereotype.Service;

import java.util.List;


public interface CategoryService {

//列表分页查询
     PageResult  page(CategoryPageQueryDTO categoryPageQueryDTO)  ;



     //添加分类
     void save(CategoryDTO categoryDTO);

//修改分类
    void update(CategoryDTO categoryDTO);


    //设置状态
    void updateByStatus(Long id, Integer status);

    //删除分类
    void deleteById(Long id);

    //根据类型去查分类
    List<Category> list(Integer type);
}
