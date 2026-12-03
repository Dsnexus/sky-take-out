package com.sky.controller.admin;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/admin/setmeal")
@Validated
public class SetmealController {
    @Autowired
    private SetmealService setmealService;
@GetMapping("/page")
    public Result page(  SetmealPageQueryDTO setmealPageQueryDTO){
log.info("套餐分页查询{}",setmealPageQueryDTO);
    PageResult page = setmealService.page(setmealPageQueryDTO);

    return  Result.success(page);
}

@CacheEvict(cacheNames = "setmealCache",key = "#setmealDTO.categoryId")
@PostMapping
public Result save(@Valid @RequestBody SetmealDTO setmealDTO){
    log.info("套餐新增操作{}",setmealDTO);
         setmealService.save(setmealDTO);
    return  Result.success();
}
/**
 * 根据套餐id查询套餐和套餐下的菜品信息
 */
@GetMapping("/{id}")
public Result setmealbyId(@PathVariable Long id){

    SetmealVO setmealVO = setmealService.setmealbyId(id);

    return  Result.success(setmealVO);
}

/**
 * 修改套餐
 */
@CacheEvict(cacheNames ="setmealCache",allEntries = true)
@PutMapping
public  Result updateSetMeal(@Valid @RequestBody SetmealDTO setmealDTO){
    log.info("修改套餐查询{}",setmealDTO);
   setmealService.update(setmealDTO);
    return Result.success();
}
/**
 * 修改套餐状态
 */
@CacheEvict(cacheNames ="setmealCache",allEntries = true)
@PostMapping("/status/{status}")
public  Result updateStatus(@PathVariable Integer status ,@RequestParam Long id){
    log.info("修改套餐状态{}{}",id,status);
    setmealService.updateStatus(id,status);
    return Result.success();
}

    /**
     * 删除套餐
     */
    @CacheEvict(cacheNames ="setmealCache",allEntries = true)
    @DeleteMapping
    public Result deleteByIds(@RequestParam List<Long> ids){
        setmealService.deleteByIds(ids);

        return  Result.success();
    }
}
