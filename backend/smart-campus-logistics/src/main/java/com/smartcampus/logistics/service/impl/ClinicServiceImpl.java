package com.smartcampus.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.logistics.dto.ClinicVisitDTO;
import com.smartcampus.logistics.dto.MedicineDTO;
import com.smartcampus.logistics.dto.MedicineStockDTO;
import com.smartcampus.logistics.entity.ClinicMedicine;
import com.smartcampus.logistics.entity.ClinicVisit;
import com.smartcampus.logistics.mapper.ClinicMedicineMapper;
import com.smartcampus.logistics.mapper.ClinicVisitMapper;
import com.smartcampus.logistics.service.ClinicService;
import com.smartcampus.notice.dto.NoticeCreateDTO;
import com.smartcampus.notice.dto.NoticePublishDTO;
import com.smartcampus.notice.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 医务室管理服务实现
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Service
public class ClinicServiceImpl implements ClinicService {
    
    private final ClinicVisitMapper clinicVisitMapper;
    private final ClinicMedicineMapper clinicMedicineMapper;
    
    @Autowired(required = false)
    @Lazy
    private NoticeService noticeService;
    
    public ClinicServiceImpl(ClinicVisitMapper clinicVisitMapper, 
                             ClinicMedicineMapper clinicMedicineMapper) {
        this.clinicVisitMapper = clinicVisitMapper;
        this.clinicMedicineMapper = clinicMedicineMapper;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClinicVisit registerVisit(ClinicVisitDTO visitDTO) {
        ClinicVisit visit = new ClinicVisit();
        visit.setPatientId(visitDTO.getPatientId());
        visit.setPatientName(visitDTO.getPatientName());
        visit.setPatientType(visitDTO.getPatientType());
        visit.setSymptoms(visitDTO.getSymptoms());
        visit.setDiagnosis(visitDTO.getDiagnosis());
        visit.setPrescription(visitDTO.getPrescription());
        visit.setDoctorId(visitDTO.getDoctorId());
        visit.setDoctorName(visitDTO.getDoctorName());
        visit.setVisitDate(LocalDateTime.now());
        visit.setRemark(visitDTO.getRemark());
        
        clinicVisitMapper.insert(visit);
        return visit;
    }
    
    @Override
    public ClinicVisit getVisitById(Long id) {
        ClinicVisit visit = clinicVisitMapper.selectById(id);
        if (visit == null) {
            throw new BusinessException("就诊记录不存在");
        }
        return visit;
    }
    
    @Override
    public IPage<ClinicVisit> listVisits(Page<ClinicVisit> page, ClinicVisitDTO queryDTO) {
        LambdaQueryWrapper<ClinicVisit> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO != null) {
            if (queryDTO.getPatientId() != null) {
                wrapper.eq(ClinicVisit::getPatientId, queryDTO.getPatientId());
            }
            if (StringUtils.hasText(queryDTO.getPatientName())) {
                wrapper.like(ClinicVisit::getPatientName, queryDTO.getPatientName());
            }
            if (queryDTO.getDoctorId() != null) {
                wrapper.eq(ClinicVisit::getDoctorId, queryDTO.getDoctorId());
            }
        }

        wrapper.orderByDesc(ClinicVisit::getVisitDate);
        return clinicVisitMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClinicVisit updateVisit(ClinicVisit visit) {
        if (visit == null || visit.getId() == null) {
            throw new BusinessException("就诊记录不存在");
        }
        clinicVisitMapper.updateById(visit);
        return clinicVisitMapper.selectById(visit.getId());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClinicMedicine createMedicine(MedicineDTO medicineDTO) {
        ClinicMedicine medicine = new ClinicMedicine();
        medicine.setMedicineName(medicineDTO.getMedicineName());
        medicine.setMedicineCode(medicineDTO.getMedicineCode());
        medicine.setSpecification(medicineDTO.getSpecification());
        medicine.setQuantity(medicineDTO.getQuantity());
        medicine.setUnit(medicineDTO.getUnit());
        medicine.setUnitPrice(medicineDTO.getUnitPrice());
        medicine.setSupplier(medicineDTO.getSupplier());
        medicine.setExpiryDate(medicineDTO.getExpiryDate());
        medicine.setSafetyStock(medicineDTO.getSafetyStock());
        
        clinicMedicineMapper.insert(medicine);
        return medicine;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClinicMedicine updateMedicine(Long id, MedicineDTO medicineDTO) {
        ClinicMedicine medicine = clinicMedicineMapper.selectById(id);
        if (medicine == null) {
            throw new BusinessException("药品不存在");
        }
        
        medicine.setMedicineName(medicineDTO.getMedicineName());
        medicine.setMedicineCode(medicineDTO.getMedicineCode());
        medicine.setSpecification(medicineDTO.getSpecification());
        medicine.setQuantity(medicineDTO.getQuantity());
        medicine.setUnit(medicineDTO.getUnit());
        medicine.setUnitPrice(medicineDTO.getUnitPrice());
        medicine.setSupplier(medicineDTO.getSupplier());
        medicine.setExpiryDate(medicineDTO.getExpiryDate());
        medicine.setSafetyStock(medicineDTO.getSafetyStock());
        
        clinicMedicineMapper.updateById(medicine);
        return clinicMedicineMapper.selectById(medicine.getId());
    }
    
    @Override
    public List<ClinicMedicine> listMedicines(String keyword) {
        LambdaQueryWrapper<ClinicMedicine> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ClinicMedicine::getMedicineName, keyword)
                   .or()
                   .like(ClinicMedicine::getMedicineCode, keyword);
        }
        
        return clinicMedicineMapper.selectList(wrapper);
    }
    
    @Override
    public List<ClinicMedicine> listLowStockMedicines(Integer threshold) {
        LambdaQueryWrapper<ClinicMedicine> wrapper = new LambdaQueryWrapper<>();
        
        if (threshold != null) {
            wrapper.le(ClinicMedicine::getQuantity, threshold);
        } else {
            // 默认查询库存低于安全库存的药品
            wrapper.apply("quantity <= safety_stock");
        }
        
        wrapper.orderByAsc(ClinicMedicine::getQuantity);
        return clinicMedicineMapper.selectList(wrapper);
    }

    @Override
    public List<ClinicMedicine> getLowStockMedicines() {
        return clinicMedicineMapper.selectLowStockMedicines();
    }

    @Override
    public List<ClinicMedicine> listExpiringMedicines(Integer days) {
        LocalDate expiryDate = LocalDate.now().plusDays(days);
        
        LambdaQueryWrapper<ClinicMedicine> wrapper = new LambdaQueryWrapper<>();
        wrapper.le(ClinicMedicine::getExpiryDate, expiryDate)
               .ge(ClinicMedicine::getExpiryDate, LocalDate.now());
        
        wrapper.orderByAsc(ClinicMedicine::getExpiryDate);
        return clinicMedicineMapper.selectList(wrapper);
    }
    
    @Override
    public BigDecimal calculateFee(Long visitId) {
        ClinicVisit visit = getVisitById(visitId);
        
        // 根据就诊类型计算基础费用
        BigDecimal baseFee = calculateBaseFeeByType(visit.getSymptoms());
        
        // 如果有处方，增加药品费用（实际项目中应解析处方中的药品ID和数量）
        BigDecimal medicineFee = visit.getPrescription() != null && !visit.getPrescription().isEmpty() 
            ? BigDecimal.valueOf(30.00) 
            : BigDecimal.ZERO;
            
        return baseFee.add(medicineFee);
    }
    
    /**
     * 根据症状类型计算基础诊疗费
     */
    private BigDecimal calculateBaseFeeByType(String symptoms) {
        if (symptoms == null || symptoms.isEmpty()) {
            return BigDecimal.valueOf(20.00); // 普通挂号费
        }
        // 根据症状关键词判断诊疗复杂度
        if (symptoms.contains("发热") || symptoms.contains("咳嗽")) {
            return BigDecimal.valueOf(30.00); // 常见疾病诊疗费
        } else if (symptoms.contains("外伤") || symptoms.contains("骨折")) {
            return BigDecimal.valueOf(50.00); // 外伤处理费
        }
        return BigDecimal.valueOf(25.00); // 默认诊疗费
    }
    
    @Override
    public ClinicMedicine getMedicineById(Long id) {
        ClinicMedicine medicine = clinicMedicineMapper.selectById(id);
        if (medicine == null) {
            throw new BusinessException("药品不存在");
        }
        return medicine;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClinicMedicine stockIn(MedicineStockDTO stockDTO) {
        ClinicMedicine medicine = getMedicineById(stockDTO.getMedicineId());
        medicine.setQuantity(medicine.getQuantity() + stockDTO.getQuantity());
        clinicMedicineMapper.updateById(medicine);
        return medicine;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClinicMedicine stockOut(MedicineStockDTO stockDTO) {
        ClinicMedicine medicine = getMedicineById(stockDTO.getMedicineId());
        if (medicine.getQuantity() < stockDTO.getQuantity()) {
            throw new BusinessException("库存不足");
        }
        medicine.setQuantity(medicine.getQuantity() - stockDTO.getQuantity());
        clinicMedicineMapper.updateById(medicine);
        return medicine;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClinicMedicine deductStock(Long medicineId, Integer quantity) {
        ClinicMedicine medicine = getMedicineById(medicineId);
        
        if (medicine.getQuantity() < quantity) {
            throw new BusinessException("库存不足");
        }
        
        medicine.setQuantity(medicine.getQuantity() - quantity);
        clinicMedicineMapper.updateById(medicine);
        return medicine;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClinicMedicine replenishStock(Long medicineId, Integer quantity) {
        ClinicMedicine medicine = getMedicineById(medicineId);
        medicine.setQuantity(medicine.getQuantity() + quantity);
        clinicMedicineMapper.updateById(medicine);
        return medicine;
    }
    
    @Override
    public int sendStockAlerts() {
        List<ClinicMedicine> lowStockMedicines = getLowStockMedicines();
        if (lowStockMedicines.isEmpty() || noticeService == null) {
            return 0;
        }

        NoticeCreateDTO noticeCreateDTO = buildStockAlertNotice(lowStockMedicines);
        Long noticeId = noticeService.create(noticeCreateDTO);

        NoticePublishDTO publishDTO = new NoticePublishDTO();
        publishDTO.setId(noticeId);
        noticeService.publish(publishDTO);

        return lowStockMedicines.size();
    }

    private NoticeCreateDTO buildStockAlertNotice(List<ClinicMedicine> lowStockMedicines) {
        StringBuilder contentBuilder = new StringBuilder();
        contentBuilder.append("<p>以下药品库存已低于安全阈值，请及时补货：</p><ul>");
        lowStockMedicines.forEach(medicine ->
            contentBuilder.append("<li>")
                .append(medicine.getMedicineName())
                .append("：当前库存")
                .append(medicine.getQuantity())
                .append("，安全库存")
                .append(medicine.getSafetyStock())
                .append("</li>")
        );
        contentBuilder.append("</ul>");

        NoticeCreateDTO noticeCreateDTO = new NoticeCreateDTO();
        noticeCreateDTO.setTitle("医务室库存预警通知");
        noticeCreateDTO.setContent(contentBuilder.toString());
        noticeCreateDTO.setNoticeType("LOGISTICS");
        noticeCreateDTO.setTargetType("ROLE");
        noticeCreateDTO.setTargetValue("[\"LOGISTICS_MANAGER\"]");
        noticeCreateDTO.setPublishDept("后勤保障部");
        noticeCreateDTO.setPushChannels("SITE_MESSAGE");
        return noticeCreateDTO;
    }
    
    @Override
    public Long getTotalMedicineCount() {
        return clinicMedicineMapper.countAll();
    }
    
    @Override
    public Long getLowStockCount() {
        return clinicMedicineMapper.countLowStock();
    }
}
