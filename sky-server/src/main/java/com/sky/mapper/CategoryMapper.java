package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotion.AutoFill;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {




    Page<Category> query(CategoryPageQueryDTO categoryPageQueryDTO);



@AutoFill(value = OperationType.INSERT)
    @Insert("insert into  category(name,type,sort,status,create_time,update_time,create_user,update_user)values (#{name},#{type},#{sort},#{status},#{createTime},#{updateTime},#{createUser},#{updateUser})")
    void save(Category category);
    @AutoFill(value = OperationType.UPDATE)
    void update(Category  category);
@Delete("delete  from category where id=#{id}")
    void deleteById(Long id);

    List<Category> list(Integer type);
}
