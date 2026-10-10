package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotion.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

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
@Update("update setmeal set status=#{status} ,update_time=#{updateTime},update_user=#{updateUser} where id=#{id}")
    void updateStatus(Setmeal setmeal);

    void deleteByIds(List<Long> ids);


    /**
     * 动态条件查询套餐
     * @param setmeal
     * @return
     */
    List<Setmeal> list(Setmeal setmeal);

    /**
     * 根据套餐id查询菜品选项
     * @param setmealId
     * @return
     */
    @Select("select sd.name, sd.copies, d.image, d.description " +
            "from setmeal_dish sd left join dish d on sd.dish_id = d.id " +
            "where sd.setmeal_id = #{setmealId}")
    List<DishItemVO> getDishItemBySetmealId(Long setmealId);


    /**
     * 根据条件统计套餐数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);
}
