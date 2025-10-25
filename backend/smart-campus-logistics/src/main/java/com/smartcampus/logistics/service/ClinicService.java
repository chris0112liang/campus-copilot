package com.smartcampus.logistics.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.logistics.dto.ClinicVisitDTO;
import com.smartcampus.logistics.dto.MedicineDTO;
import com.smartcampus.logistics.dto.MedicineStockDTO;
import com.smartcampus.logistics.entity.ClinicMedicine;
import com.smartcampus.logistics.entity.ClinicVisit;

import java.math.BigDecimal;
import java.util.List;

/**
 * 医务室管理服务接口
 *
 * @author BaSui
 * @date 2025-10-19
 */
public interface ClinicService {
    
    /**
     * 登记就诊
     */
    ClinicVisit registerVisit(ClinicVisitDTO visitDTO);

    ClinicVisit updateVisit(ClinicVisit visit);

    ClinicVisit getVisitById(Long id);

    IPage<ClinicVisit> listVisits(Page<ClinicVisit> page, ClinicVisitDTO queryDTO);

    BigDecimal calculateFee(Long visitId);

    ClinicMedicine createMedicine(MedicineDTO medicineDTO);

    ClinicMedicine updateMedicine(Long id, MedicineDTO medicineDTO);

    List<ClinicMedicine> listMedicines(String keyword);

    ClinicMedicine getMedicineById(Long id);

    List<ClinicMedicine> listLowStockMedicines(Integer threshold);

    List<ClinicMedicine> listExpiringMedicines(Integer days);

    ClinicMedicine deductStock(Long medicineId, Integer quantity);

    ClinicMedicine replenishStock(Long medicineId, Integer quantity);

    ClinicMedicine stockIn(MedicineStockDTO stockDTO);

    ClinicMedicine stockOut(MedicineStockDTO stockDTO);

    List<ClinicMedicine> getLowStockMedicines();

    int sendStockAlerts();

    Long getTotalMedicineCount();

    Long getLowStockCount();
}
