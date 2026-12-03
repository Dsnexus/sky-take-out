package com.sky.controller.admin;


import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/admin/dish")
@Validated
public class DishController {
@Autowired
private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;
    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result page(DishPageQueryDTO dishPageQueryDTO){
      log.info("分页查询");
        PageResult page = dishService.page(dishPageQueryDTO);

        return  Result.success(page);
    }

    /**
     * 新增菜品
     * @param dishDTO
     * @return
     */
    @PostMapping
public Result save(@Valid @RequestBody DishDTO dishDTO){
    log.info("新增菜品");
        dishService.save(dishDTO);

        //清理缓存数据
        String key ="dish_id"+dishDTO.getCategoryId();
        clearnCahe(key);
        return  Result.success();
}

/**
 * 删除菜品
 */
@DeleteMapping
public Result deleteByIds(@RequestParam List<Long> ids){
    dishService.deleteByIds(ids);
//将多有以dish下划线开头的都删掉

    clearnCahe("dish_*");


    return  Result.success();
}

    /**
     * 根据菜品id查询
     */
    @GetMapping("/{id}")
    public Result<DishVO>  dishById(@PathVariable Long id){
        DishVO dishVO = dishService.dishById(id);
        return  Result.success(dishVO);
    }
//修改菜品
@PutMapping
public  Result updateDish(@Valid @RequestBody DishDTO dishDTO){


    dishService.updateDish(dishDTO);
    //将多有以dish下划线开头的都删掉

    clearnCahe("dish_*");
    return  Result.success();
}


//修改菜品状态
    @PostMapping("/status/{status}")
    public Result updateStatus(@PathVariable Integer status ,@RequestParam Long id){

        dishService.updateStatus(id,status);
        //将多有以dish下划线开头的都删掉
        clearnCahe("dish_*");
        return Result.success();
    }

    @GetMapping("/list")
    public Result list(@RequestParam Integer categoryId){

        List<Dish> dishes = dishService.listById(categoryId);
        return  Result.success(dishes);
    }



    private void clearnCahe(String pattrn){
        //将多有以dish下划线开头的都删掉
        Set keys = redisTemplate.keys(pattrn);
        redisTemplate.delete(keys);


    }
}
