package com.sky.controller.admin;


import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/admin/dish")
public class DishController {
@Autowired
private DishService dishService;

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
public Result save(@RequestBody DishDTO dishDTO){
    log.info("新增菜品");
        dishService.save(dishDTO);

return  Result.success();
}

/**
 * 删除菜品
 */
@DeleteMapping
public Result deleteByIds(@RequestParam List<Long> ids){
    dishService.deleteByIds(ids);

    return  Result.success();
}










}
