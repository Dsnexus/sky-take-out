package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotion.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SetmealMapper {

    //查询套餐分类下没有套餐

    @Select("select count(*) from setmeal where category_id=#{id}")
    Integer selectbyId(Long id);


    Page<SetmealVO> page(SetmealPageQueryDTO setmealPageQueryDTO);



    @AutoFill(value = OperationType.INSERT)
    void save(Setmeal setmeal);


    /**
     * 查询套餐信息
     * @param id
     */
    @Select("select  * from setmeal where  id=#{id}")
    Setmeal setmealbyId(Long id);
@AutoFill(value=OperationType.UPDATE)
    void update(Setmeal setmeal);
    @AutoFill(value=OperationType.UPDATE)
@Update("update setmeal set status=#{status} where id=#{id}")
    void updateStatus(Long id, Integer status);

    void deleteByIds(List<Long> ids);
}
