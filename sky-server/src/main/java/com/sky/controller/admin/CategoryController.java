package com.sky.controller.admin;


import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/admin/category")
@Validated
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 列表分页查询
     */
    @GetMapping("/page")
    public Result<PageResult> page(CategoryPageQueryDTO categoryPageQueryDTO) {

        log.info("分类管理的分页查询的信息{}", categoryPageQueryDTO);
        PageResult page = categoryService.page(categoryPageQueryDTO);


        return Result.success(page);
    }


    //新增分类
    @PostMapping
    public Result save(@Valid @RequestBody CategoryDTO categoryDTO) {

        log.info("新增分类的信息{}", categoryDTO);
        categoryService.save(categoryDTO);
        return Result.success();
    }


    /**
     * 修改分类
     */

    @PutMapping
    public Result update(@Valid @RequestBody CategoryDTO categoryDTO) {
        log.info("修改分类的信息{}", categoryDTO);
        categoryService.update(categoryDTO);
        return Result.success();
    }

    @PostMapping("/status/{status}")
    public Result updateByStatus(@RequestParam Long id, @PathVariable Integer status) {

        //     log.info("修改分类状态的信息{},{}", id,status);
        categoryService.updateByStatus(id, status);
        return Result.success();

    }

    /**
     * 删除
     * @param id
     * @return
     */
    @DeleteMapping
    public Result updateByStatus(@RequestParam Long id ) {

            log.info("删除分类状态的信息{}", id );
        categoryService.deleteById(id);
        return Result.success();

    }

@GetMapping("/list")
    public  Result list(@RequestParam  Integer type){

    List<Category> list = categoryService.list(type);
    return  Result.success(list);
    }
}
