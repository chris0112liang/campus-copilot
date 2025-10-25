package com.smartcampus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.logistics.entity.ClinicMedicine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ClinicMedicineMapper extends BaseMapper<ClinicMedicine> {
    
    /**
     * 查询低库存药品（库存低于安全库存）
     */
    @Select("SELECT * FROM clinic_medicine WHERE quantity <= safety_stock ORDER BY quantity ASC")
    List<ClinicMedicine> selectLowStockMedicines();
    
    /**
     * 统计药品总数
     */
    @Select("SELECT COUNT(*) FROM clinic_medicine")
    Long countAll();
    
    /**
     * 统计低库存药品数量
     */
    @Select("SELECT COUNT(*) FROM clinic_medicine WHERE quantity <= safety_stock")
    Long countLowStock();
}
