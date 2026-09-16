package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AddressBookServiceImpl implements AddressBookService {

    @Autowired
    private AddressBookMapper addressBookMapper;

    //添加地址
    @Override
    public void addressAdd(AddressBook addressBook) {

        AddressBook adr = new AddressBook();
        Long userId = BaseContext.getCurrentId();
        adr.setUserId(userId);

        //判断当前用户是否有地址 没有地址则添加的第一个地址是默认地址1
        List<AddressBook> list = addressBookMapper.list(adr);
        BeanUtils.copyProperties(addressBook, adr);
        adr.setUserId(userId);
        if (list != null && list.size() > 0) {

            adr.setIsDefault(0);
        } else {
            adr.setIsDefault(1);
        }

        //有地址则默认添加的是0
        addressBookMapper.addressAdd(adr);

    }

    //查询地址列表
    @Override
    public List<AddressBook> list() {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(BaseContext.getCurrentId());
        List<AddressBook> list = addressBookMapper.list(addressBook);
        return list;
    }

    //查询默认地址
    @Override
    public AddressBook Addrdefault() {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(1);
        List<AddressBook> list = addressBookMapper.list(addressBook);
        if (list != null && list.size() > 0) {
            addressBook = list.get(0);
        }
        return addressBook;
    }

    //根据id查询地址信息
    @Override
    public AddressBook selectById(Long id) {
        AddressBook query = new AddressBook();
        query.setId(id);
        query.setUserId(BaseContext.getCurrentId());
        AddressBook adr = addressBookMapper.list(query).get(0);

        return adr;
    }


    //修改地址
    @Override
    public void update(AddressBook addressBook) {
        //构建查询对象
        AddressBook query = new AddressBook();
        query.setId(addressBook.getId());
        query.setUserId(BaseContext.getCurrentId());
        List<AddressBook> list = addressBookMapper.list(query);
        //获取当前用户的默认地址
        if (list != null && list.size() > 0) {
            Integer isDefault = list.get(0).getIsDefault();
            addressBook.setIsDefault(isDefault);
        }
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBookMapper.update(addressBook);
    }

    //设置默认值
    @Override
    @Transactional
    public void AddressDefault(AddressBook addressBook) {
        Long currentId = BaseContext.getCurrentId();
        //第一步：把当前用户所有地址的默认值都取消（一条SQL）
        addressBookMapper.cancelDefault(currentId);
        //第二步：把目标地址设为默认（一条SQL）
        addressBook.setUserId(currentId);
        addressBook.setIsDefault(1);
        addressBookMapper.update(addressBook);
    }

    @Override
    public void AddressDel(Long id) {
        Long userId = BaseContext.getCurrentId();

        addressBookMapper.AddressDel(id,userId);

    }


}
