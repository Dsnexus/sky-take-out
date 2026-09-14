package com.sky.controller.user;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.result.Result;
import com.sky.service.ShoppingCartService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/user/shoppingCart")
public class ShoppingCartController {
    @Autowired
private ShoppingCartService shoppingCartService;

    @PostMapping("/add")
    public Result add(@RequestBody ShoppingCartDTO shoppingCartDTO){
log.info("添加购物车{}",shoppingCartDTO);
        shoppingCartService.addShoppingCart(shoppingCartDTO);
        return  Result.success();
    }


    @GetMapping("/list")
    public Result list(){
        log.info("查询购物车{}");
        List<ShoppingCart> list = shoppingCartService.list();
        return  Result.success(list);
    }

@DeleteMapping("/clean")
    public Result delete(){

        shoppingCartService.delete();

        return  Result.success();
    }
    @PostMapping("/sub")
    public Result sub(@RequestBody  ShoppingCartDTO shoppingCartDTO){

        shoppingCartService.deleteById(shoppingCartDTO);

        return Result.success();
    }


}
