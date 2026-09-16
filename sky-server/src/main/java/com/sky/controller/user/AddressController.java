package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.result.Result;
import com.sky.service.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/addressBook")
@Slf4j
public class AddressController {

    @Autowired
    private AddressBookService addressBookService;

    //添加地址
    @PostMapping
    public Result addressAdd(@RequestBody AddressBook addressBook){
        Long currentId = BaseContext.getCurrentId();
        log.info("微信用户currentId：{}",currentId);
        addressBookService.addressAdd(addressBook);
        return  Result.success();
    }

    //查询地址
    @GetMapping("/list")
    public Result<List<AddressBook>> list(){
        List<AddressBook> list = addressBookService.list();
        return  Result.success(list);
    }

    //根据id查询地址详情
    @GetMapping("/{id}")
    public Result<AddressBook> selectById(@PathVariable Long id){
        AddressBook addressBook = addressBookService.selectById(id);
        return  Result.success(addressBook);
    }

    //查询默认地址
    @GetMapping("/default")
    public Result<AddressBook> Addrdefault(){
        AddressBook list = addressBookService.Addrdefault();
        return  Result.success(list);
    }

    //修改地址
    @PutMapping
    public Result update(@RequestBody AddressBook addressBook){
        addressBookService.update(addressBook);
        return  Result.success();
    }

    //设置默认地址
    @PutMapping("/default")
    public Result AddressDefault(@RequestBody AddressBook addressBook){
        log.info("设置默认值的id：{}",addressBook.getId());
 addressBookService.AddressDefault(addressBook);
        return  Result.success();
    }

//删除地址信息
    @DeleteMapping
public Result AddressDel(@RequestParam Long id){
    log.info("删除的id：{}",id);
     addressBookService.AddressDel(id);
    return  Result.success();
}
}
