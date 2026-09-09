package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SetmealMapper {

    //查询套餐分类下没有套餐

    @Select("select count(*) from setmeal where category_id=#{id}")
    Integer selectbyId(Long id);


}
