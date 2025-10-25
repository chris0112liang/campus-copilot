package com.smartcampus.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.logistics.dto.ExpressDTO;
import com.smartcampus.logistics.entity.ExpressPackage;
import com.smartcampus.logistics.enums.ExpressStatus;
import com.smartcampus.logistics.mapper.ExpressPackageMapper;
import com.smartcampus.logistics.service.ExpressService;
import com.smartcampus.notice.dto.NoticeCreateDTO;
import com.smartcampus.notice.dto.NoticePublishDTO;
import com.smartcampus.notice.service.NoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 快递管理服务实现
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Slf4j
@Service
public class ExpressServiceImpl implements ExpressService {
    
    private final ExpressPackageMapper expressPackageMapper;
    
    @Autowired(required = false)
    @Lazy
    private NoticeService noticeService;
    
    public ExpressServiceImpl(ExpressPackageMapper expressPackageMapper) {
        this.expressPackageMapper = expressPackageMapper;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpressPackage receiveExpress(ExpressDTO expressDTO) {
        ExpressPackage express = new ExpressPackage();
        BeanUtils.copyProperties(expressDTO, express);
        
        // 生成取件码
        express.setPickupCode(generatePickupCode());
        express.setStatus(ExpressStatus.ARRIVED);
        express.setArrivalTime(LocalDateTime.now());
        
        expressPackageMapper.insert(express);
        
        // 发送通知给收件人
        sendArrivalNotification(express);
        
        return express;
    }
    
    @Override
    public String generatePickupCode() {
        String pickupCode;
        int maxRetries = 10;
        int retries = 0;
        
        do {
            // 生成6位数字取件码
            pickupCode = String.format("%06d", ThreadLocalRandom.current().nextInt(1000000));
            
            // 检查是否重复
            LambdaQueryWrapper<ExpressPackage> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ExpressPackage::getPickupCode, pickupCode);
            Long count = expressPackageMapper.selectCount(wrapper);
            
            if (count == 0) {
                return pickupCode;
            }
            
            retries++;
        } while (retries < maxRetries);
        
        throw new BusinessException("生成取件码失败，请重试");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpressPackage updateExpressStatus(Long id, ExpressStatus status) {
        ExpressPackage express = getExpressById(id);
        express.setStatus(status);
        expressPackageMapper.updateById(express);
        return express;
    }
    
    @Override
    public ExpressPackage getExpressById(Long id) {
        ExpressPackage express = expressPackageMapper.selectById(id);
        if (express == null) {
            throw new BusinessException("快递不存在");
        }
        return express;
    }
    
    @Override
    public List<ExpressPackage> listMyExpress(Long recipientId, ExpressStatus status) {
        LambdaQueryWrapper<ExpressPackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpressPackage::getRecipientId, recipientId)
               .eq(status != null, ExpressPackage::getStatus, status)
               .orderByDesc(ExpressPackage::getArrivalTime);
        return expressPackageMapper.selectList(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpressPackage pickupExpress(Long id, String pickupCode) {
        ExpressPackage express = getExpressById(id);
        
        // 验证取件码
        if (!express.getPickupCode().equals(pickupCode)) {
            throw new BusinessException("取件码错误");
        }
        
        // 更新状态
        express.setStatus(ExpressStatus.PICKED_UP);
        express.setPickupTime(LocalDateTime.now());
        expressPackageMapper.updateById(express);
        
        return express;
    }
    
    @Override
    public List<ExpressPackage> listOverdueExpress(Integer days) {
        LambdaQueryWrapper<ExpressPackage> wrapper = new LambdaQueryWrapper<>();
        LocalDateTime deadline = LocalDateTime.now().minusDays(days);
        wrapper.eq(ExpressPackage::getStatus, ExpressStatus.ARRIVED)
               .lt(ExpressPackage::getArrivalTime, deadline);
        return expressPackageMapper.selectList(wrapper);
    }
    
    @Override
    public Map<String, Long> calculateStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        LambdaQueryWrapper<ExpressPackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(ExpressPackage::getArrivalTime, startDate, endDate);
        
        List<ExpressPackage> allExpress = expressPackageMapper.selectList(wrapper);
        
        Map<String, Long> statistics = new HashMap<>();
        statistics.put("total", (long) allExpress.size());
        statistics.put("arrived", allExpress.stream()
            .filter(e -> ExpressStatus.ARRIVED.equals(e.getStatus()))
            .count());
        statistics.put("picked_up", allExpress.stream()
            .filter(e -> ExpressStatus.PICKED_UP.equals(e.getStatus()))
            .count());
        
        return statistics;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchNotifyPickup(List<Long> expressIds) {
        if (expressIds == null || expressIds.isEmpty()) {
            return 0;
        }
        
        // 实现批量通知逻辑
        int successCount = 0;
        for (Long expressId : expressIds) {
            try {
                ExpressPackage express = expressPackageMapper.selectById(expressId);
                if (express != null) {
                    sendPickupNotification(express);
                    successCount++;
                }
            } catch (Exception e) {
                log.error("发送取件通知失败: expressId={}", expressId, e);
            }
        }
        
        return successCount;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createExpress(com.smartcampus.logistics.dto.ExpressCreateDTO createDTO) {
        // 检查快递单号是否重复
        ExpressPackage existing = expressPackageMapper.selectByTrackingNo(createDTO.getTrackingNo());
        if (existing != null) {
            throw new BusinessException("快递单号已存在");
        }
        
        ExpressPackage express = new ExpressPackage();
        express.setTrackingNo(createDTO.getTrackingNo());
        express.setCourier(createDTO.getCourier());
        express.setRecipientId(createDTO.getRecipientId());
        express.setRecipientName(createDTO.getRecipientName());
        express.setRecipientPhone(createDTO.getRecipientPhone());
        express.setRemark(createDTO.getRemark());
        
        // 生成取件码
        express.setPickupCode(generatePickupCode());
        express.setStatus(ExpressStatus.PENDING);
        express.setArrivalTime(LocalDateTime.now());
        
        expressPackageMapper.insert(express);
        return express.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pickupExpress(String pickupCode) {
        ExpressPackage express = expressPackageMapper.selectByPickupCode(pickupCode);
        if (express == null) {
            throw new BusinessException("取件码不存在");
        }
        
        if (ExpressStatus.PICKED_UP.equals(express.getStatus())) {
            throw new BusinessException("快递已取件");
        }
        
        express.setStatus(ExpressStatus.PICKED_UP);
        express.setPickupTime(LocalDateTime.now());
        expressPackageMapper.updateById(express);
    }
    
    @Override
    public List<ExpressPackage> getOverduePackages() {
        return expressPackageMapper.selectOverduePackages();
    }
    
    @Override
    public int sendOverdueReminders() {
        List<ExpressPackage> overduePackages = getOverduePackages();
        
        // 调用通知服务发送提醒
        int successCount = 0;
        for (ExpressPackage express : overduePackages) {
            try {
                sendOverdueNotification(express);
                successCount++;
            } catch (Exception e) {
                log.error("发送超期提醒失败: expressId={}", express.getId(), e);
            }
        }
        
        return successCount;
    }
    
    @Override
    public Long countByRecipient(Long recipientId) {
        return expressPackageMapper.countByRecipient(recipientId);
    }
    
    // ==================== 私有方法：通知功能 ====================
    
    /**
     * 发送快递到达通知
     *
     * @param express 快递包裹
     */
    private void sendArrivalNotification(ExpressPackage express) {
        if (noticeService == null) {
            log.warn("通知服务未配置，跳过发送快递到达通知");
            return;
        }
        
        try {
            NoticeCreateDTO noticeDTO = new NoticeCreateDTO();
            noticeDTO.setTitle("快递到达通知");
            noticeDTO.setContent(String.format(
                "<p>您好，%s：</p>" +
                "<p>您的快递已到达，请尽快取件。</p>" +
                "<ul>" +
                "<li>快递单号：%s</li>" +
                "<li>快递公司：%s</li>" +
                "<li>取件码：<strong>%s</strong></li>" +
                "<li>到达时间：%s</li>" +
                "</ul>" +
                "<p style='color:red;'>提示：快递在驿站存放超过3天后，可能会产生滞留费用，请尽快取件！</p>",
                express.getRecipientName(),
                express.getTrackingNo(),
                express.getCourier(),
                express.getPickupCode(),
                express.getArrivalTime()
            ));
            noticeDTO.setNoticeType("SYSTEM");
            noticeDTO.setTargetType("CUSTOM");
            noticeDTO.setTargetValue(String.format("[%d]", express.getRecipientId()));
            noticeDTO.setPushChannels("SITE_MESSAGE");
            noticeDTO.setPublishDept("后勤服务中心");
            
            Long noticeId = noticeService.create(noticeDTO);
            
            // 立即发布通知（publishTime=null表示立即发布）
            NoticePublishDTO publishDTO = new NoticePublishDTO();
            publishDTO.setId(noticeId);
            publishDTO.setPublishTime(null);
            noticeService.publish(publishDTO);
            
            log.info("快递到达通知发送成功: expressId={}, noticeId={}", express.getId(), noticeId);
        } catch (Exception e) {
            log.error("发送快递到达通知失败: expressId={}", express.getId(), e);
        }
    }
    
    /**
     * 发送取件提醒通知
     *
     * @param express 快递包裹
     */
    private void sendPickupNotification(ExpressPackage express) {
        if (noticeService == null) {
            log.warn("通知服务未配置，跳过发送取件提醒");
            return;
        }
        
        try {
            NoticeCreateDTO noticeDTO = new NoticeCreateDTO();
            noticeDTO.setTitle("快递取件提醒");
            noticeDTO.setContent(String.format(
                "<p>尊敬的%s：</p>" +
                "<p>您有快递待取，请尽快前往驿站取件。</p>" +
                "<ul>" +
                "<li>快递单号：%s</li>" +
                "<li>快递公司：%s</li>" +
                "<li>取件码：<strong style='font-size:18px;color:#ff6600;'>%s</strong></li>" +
                "</ul>" +
                "<p>取件地址：智慧校园快递驿站</p>",
                express.getRecipientName(),
                express.getTrackingNo(),
                express.getCourier(),
                express.getPickupCode()
            ));
            noticeDTO.setNoticeType("SYSTEM");
            noticeDTO.setTargetType("CUSTOM");
            noticeDTO.setTargetValue(String.format("[%d]", express.getRecipientId()));
            noticeDTO.setPushChannels("SITE_MESSAGE");
            noticeDTO.setPublishDept("后勤服务中心");
            
            Long noticeId = noticeService.create(noticeDTO);
            
            // 立即发布通知（publishTime=null表示立即发布）
            NoticePublishDTO publishDTO = new NoticePublishDTO();
            publishDTO.setId(noticeId);
            publishDTO.setPublishTime(null);
            noticeService.publish(publishDTO);
            
            log.info("取件提醒发送成功: expressId={}, noticeId={}", express.getId(), noticeId);
        } catch (Exception e) {
            log.error("发送取件提醒失败: expressId={}", express.getId(), e);
        }
    }
    
    /**
     * 发送超期快递提醒
     *
     * @param express 快递包裹
     */
    private void sendOverdueNotification(ExpressPackage express) {
        if (noticeService == null) {
            log.warn("通知服务未配置，跳过发送超期提醒");
            return;
        }
        
        try {
            long daysOverdue = java.time.Duration.between(
                express.getArrivalTime(), 
                java.time.LocalDateTime.now()
            ).toDays();
            
            NoticeCreateDTO noticeDTO = new NoticeCreateDTO();
            noticeDTO.setTitle("快递超期提醒");
            noticeDTO.setContent(String.format(
                "<p style='color:red;font-weight:bold;'>紧急提醒：%s</p>" +
                "<p>您的快递已在驿站存放<strong style='color:red;font-size:20px;'>%d天</strong>，请尽快取件！</p>" +
                "<ul>" +
                "<li>快递单号：%s</li>" +
                "<li>快递公司：%s</li>" +
                "<li>取件码：<strong style='font-size:18px;color:#ff0000;'>%s</strong></li>" +
                "<li>到达时间：%s</li>" +
                "</ul>" +
                "<p style='color:red;'>警告：继续逾期不取，可能产生滞留费用或被退回！</p>" +
                "<p>取件地址：智慧校园快递驿站</p>" +
                "<p>联系电话：0571-88888888</p>",
                express.getRecipientName(),
                daysOverdue,
                express.getTrackingNo(),
                express.getCourier(),
                express.getPickupCode(),
                express.getArrivalTime()
            ));
            noticeDTO.setNoticeType("SYSTEM");
            noticeDTO.setTargetType("CUSTOM");
            noticeDTO.setTargetValue(String.format("[%d]", express.getRecipientId()));
            noticeDTO.setPushChannels("SITE_MESSAGE,SMS");
            noticeDTO.setPublishDept("后勤服务中心");
            
            Long noticeId = noticeService.create(noticeDTO);
            
            // 立即发布通知（publishTime=null表示立即发布）
            NoticePublishDTO publishDTO = new NoticePublishDTO();
            publishDTO.setId(noticeId);
            publishDTO.setPublishTime(null);
            noticeService.publish(publishDTO);
            
            log.info("超期快递提醒发送成功: expressId={}, daysOverdue={}, noticeId={}", 
                    express.getId(), daysOverdue, noticeId);
        } catch (Exception e) {
            log.error("发送超期快递提醒失败: expressId={}", express.getId(), e);
        }
    }
}
