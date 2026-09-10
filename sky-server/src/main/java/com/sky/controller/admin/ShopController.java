package com.sky.controller.admin;

import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.bind.annotation.*;

@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Slf4j
public class ShopController {
@Autowired
    private RedisTemplate redisTemplate;
public static  final  String KEY="SHOP_STATUS";
    /**
     * 设置店铺营业状态
     * @param status
     * @return
     */
    @PutMapping("/{status}")
    public Result shopStatus(@PathVariable Integer status){
log.info("设置店铺营业状态{}",status==1?"营业中":"已打烊");

        ValueOperations valueOperations = redisTemplate.opsForValue();
        valueOperations.set(KEY,status);
        Object o = valueOperations.get(KEY);

        return  Result.success();
    }

    /**
     * 查询店铺营业状态
     * @param
     * @return
     */
    @GetMapping("/status")
    public Result<Integer> getStatus(){
        ValueOperations valueOperations = redisTemplate.opsForValue();
        Integer status = (Integer) valueOperations.get(KEY);
log.info("获取到店铺的营业状态为{}",status==1?"营业中":"已打烊");
        return  Result.success(status);
    }
}
