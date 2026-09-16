package com.sky.service;

import com.sky.entity.AddressBook;

import java.util.List;

public interface AddressBookService {

//添加单条数据
    void addressAdd(AddressBook addressBook);

    //查询地址列表
    List<AddressBook> list();
//查询默认地址
    AddressBook Addrdefault();


    //根据id查询地址信息
    AddressBook selectById(Long id);

    void update(AddressBook addressBook);

    void AddressDefault(AddressBook addressBook);

    void AddressDel(Long id);
}
