package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.BaseException;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;

    @Override
    public PageResult page(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        Page<DishVO> page = dishMapper.page(dishPageQueryDTO);
        long total = page.getTotal();

        if (total == 0) {                             // 没查到数据
            throw new BaseException(MessageConstant.DISH_NOT_FOUND);   // 抛业务异常
        }
        List<DishVO> result = page.getResult();
        return new PageResult(total, result);
    }

    //添加菜品
    @Transactional()
    @Override
    public void save(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.insert(dish);
        Long dishId = dish.getId();


        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() != 0) {
/**
 *  口味表添加数据
 */
            flavors.forEach(dishflavor -> {
                dishflavor.setDishId(dishId);
            });


            dishFlavorMapper.insertBatch(flavors);
        }
    }
//批量删除


    @Transactional
    public void deleteByIds(List<Long> ids) {
        //先判断ids中是否存在起售菜品
        for (Long id : ids) {                                   // 传统 for 比 forEach 更清晰
            Dish dish = dishMapper.getById(id);
            if (dish == null) {                                 // ① 判空
                throw new DeletionNotAllowedException("菜品不存在");
            }
            if (dish.getStatus().equals(StatusConstant.ENABLE)) {  // ② 起售不能删
                throw new DeletionNotAllowedException(dish.getName() + MessageConstant.DISH_ON_SALE);
            }
        }

        //判断ids是否有关联套餐
        List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(ids);
        if (setmealIds != null && setmealIds.size() > 0) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }

        dishMapper.deleteByIds(ids);
        dishFlavorMapper.deleByDisIds(ids);
    }

    /**
     * 根据菜品id查详情
     *
     * @param id
     */
    @Override
    public DishVO dishById(Long id) {
        Dish dish = dishMapper.getById(id);                          // Mapper 查实体
        List<DishFlavor> dishFlavors = dishFlavorMapper.dishById(id);  // 查口味
        DishVO dishVO = new DishVO();                                // 组装 VO
        BeanUtils.copyProperties(dish, dishVO);
        dishVO.setFlavors(dishFlavors);
        return dishVO;

    }

    /**
     * 修改菜品
     * @param dishDTO
     */
    @Transactional
    @Override
    public void updateDish(DishDTO dishDTO) {
        log.info("用来修改的数据{}",dishDTO);
     Dish dish=new Dish();
     BeanUtils.copyProperties(dishDTO,dish);
        Long dishId = dish.getId();
         //修改菜品信息
        dishMapper.update(dish);
        //根据菜品id删除口味
        dishMapper.deleteById(dishId);
        //从dto中获取数组
        List<DishFlavor> flavors = dishDTO.getFlavors();
        //重新对口味表复制
        if (flavors != null && flavors.size() != 0) {        // ← ② 判空
            flavors.forEach(f -> f.setDishId(dishId));        // ← ③ 关键！设置 dishId
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Dish dish = Dish.builder()
                .id(id)
                .status(status)
                .build();
        dishMapper.update(dish);

    }

    @Override
    public List<Dish> listById(Integer catoryId) {
        List<Dish> dishes = dishMapper.listById(catoryId);
return dishes;
    }

    @Override
    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    //DTO
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            //根据菜品id查询对应的口味
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }

}
