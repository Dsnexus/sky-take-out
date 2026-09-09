package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryMapperServiceImpl implements CategoryService {


    private static final Logger log = LoggerFactory.getLogger(CategoryMapperServiceImpl.class);
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 列表查询
     *
     * @param categoryPageQueryDTO
     * @return
     */
    @Override
    public PageResult page(CategoryPageQueryDTO categoryPageQueryDTO) {
        PageHelper.startPage(categoryPageQueryDTO.getPage(), categoryPageQueryDTO.getPageSize());
        Page<Category> page = categoryMapper.query(categoryPageQueryDTO);

        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 新增分类
     *
     * @param categoryDTO
     */
    @Override
    public void save(CategoryDTO categoryDTO) {
        log.info("新增分类的信息{}", categoryDTO);
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
        category.setStatus(StatusConstant.ENABLE);
     //   category.setCreateTime(LocalDateTime.now());
      //  category.setUpdateTime(LocalDateTime.now());
     //   category.setCreateUser(BaseContext.getCurrentId());
      //  category.setUpdateUser(BaseContext.getCurrentId());
        categoryMapper.save(category);
    }

    /**
     * 修改分类
     *
     * @param categoryDTO
     */
    @Override
    public void update(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO, category);
      //  category.setUpdateUser(BaseContext.getCurrentId());
       // category.setUpdateTime(LocalDateTime.now());
        categoryMapper.update(category);

    }

    /**
     * 修改分类状态
     *
     * @param id
     * @param status
     */
    @Override
    public void updateByStatus(Long id, Integer status) {
        log.info("修改分类状态的信息{},{}", id, status);
        Category category = Category.builder()
                .id(id)                              // 定位哪一行
                .status(status)                      // 改状态
             //   .updateTime(LocalDateTime.now())     // 记录修改时间
            //    .updateUser(BaseContext.getCurrentId())  // 记录修改人
                .build();
        categoryMapper.update(category);

    }

    @Override
    public void deleteById(Long id) {
log.info("删除用的{}",id);
        Integer count = dishMapper.selectbyId(id);
        if (count > 0) {

            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);

        }
        count = setmealMapper.selectbyId(id);
        if (count > 0) {

            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);

        }

        categoryMapper.deleteById(id);
    }


    @Override
    public List<Category> list(Integer type) {

        List<Category> list = categoryMapper.list(type);
        return list;
    }


}
