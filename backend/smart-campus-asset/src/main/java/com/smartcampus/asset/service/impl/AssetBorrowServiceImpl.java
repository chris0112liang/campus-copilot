package com.smartcampus.asset.service.impl;

import com.smartcampus.asset.dto.BorrowCreateDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.entity.AssetBorrow;
import com.smartcampus.asset.enums.AssetStatus;
import com.smartcampus.asset.enums.BorrowStatus;
import com.smartcampus.asset.mapper.AssetBorrowMapper;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.asset.service.AssetBorrowService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.enums.MessageReadStatus;
import com.smartcampus.notice.mapper.MessageMapper;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 资产借用服务实现
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetBorrowServiceImpl implements AssetBorrowService {
    
    private final AssetBorrowMapper borrowMapper;
    private final AssetMapper assetMapper;
    private final MessageMapper messageMapper;
    private final UserService userService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBorrow(BorrowCreateDTO dto) {
        Asset asset = assetMapper.selectById(dto.getAssetId());
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        if (asset.getStatus() != AssetStatus.IDLE) {
            throw new BusinessException("资产不是空闲状态，无法借用");
        }
        
        AssetBorrow borrow = new AssetBorrow();
        borrow.setAssetId(dto.getAssetId());
        borrow.setBorrowerId(dto.getBorrowerId());
        borrow.setBorrowDate(LocalDate.now());
        borrow.setExpectedReturnDate(dto.getExpectedReturnDate());
        borrow.setPurpose(dto.getPurpose());
        borrow.setStatus(BorrowStatus.PENDING);
        borrow.setRemark(dto.getRemark());
        
        borrowMapper.insert(borrow);
        
        asset.setStatus(AssetStatus.BORROWED);
        assetMapper.updateById(asset);
        
        return borrow.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveBorrow(Long id, String remark) {
        AssetBorrow borrow = borrowMapper.selectById(id);
        if (borrow == null) {
            throw new BusinessException("借用申请不存在");
        }
        if (borrow.getStatus() != BorrowStatus.PENDING) {
            throw new BusinessException("借用申请不是待审批状态");
        }
        
        borrow.setStatus(BorrowStatus.BORROWED);
        borrow.setApprovalRemark(remark);
        borrowMapper.updateById(borrow);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectBorrow(Long id, String reason) {
        AssetBorrow borrow = borrowMapper.selectById(id);
        if (borrow == null) {
            throw new BusinessException("借用申请不存在");
        }
        
        borrow.setStatus(BorrowStatus.RETURNED);
        borrow.setApprovalRemark(reason);
        borrowMapper.updateById(borrow);
        
        Asset asset = assetMapper.selectById(borrow.getAssetId());
        asset.setStatus(AssetStatus.IDLE);
        assetMapper.updateById(asset);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnAsset(Long id) {
        AssetBorrow borrow = borrowMapper.selectById(id);
        if (borrow == null) {
            throw new BusinessException("借用记录不存在");
        }
        if (borrow.getStatus() == BorrowStatus.RETURNED) {
            throw new BusinessException("设备已归还");
        }
        if (borrow.getStatus() != BorrowStatus.BORROWED) {
            throw new BusinessException("借用记录状态不正确");
        }
        
        borrow.setStatus(BorrowStatus.RETURNED);
        borrow.setActualReturnDate(LocalDate.now());
        borrowMapper.updateById(borrow);
        
        Asset asset = assetMapper.selectById(borrow.getAssetId());
        asset.setStatus(AssetStatus.IDLE);
        assetMapper.updateById(asset);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void renewBorrow(Long id, LocalDate newReturnDate) {
        AssetBorrow borrow = borrowMapper.selectById(id);
        if (borrow == null) {
            throw new BusinessException("借用记录不存在");
        }
        if (borrow.getStatus() != BorrowStatus.BORROWED) {
            throw new BusinessException("只能续借进行中的借用");
        }
        
        borrow.setExpectedReturnDate(newReturnDate);
        borrowMapper.updateById(borrow);
    }
    
    @Override
    public AssetBorrow getBorrowDetail(Long id) {
        return borrowMapper.selectById(id);
    }
    
    @Override
    public List<AssetBorrow> getOverdueRecords() {
        return borrowMapper.selectOverdueRecords();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int sendOverdueReminders() {
        List<AssetBorrow> overdueRecords = borrowMapper.selectOverdueRecords();
        
        if (overdueRecords.isEmpty()) {
            log.info("没有逾期记录需要提醒");
            return 0;
        }
        
        // 为每条逾期记录发送提醒消息
        LocalDateTime now = LocalDateTime.now();
        int sentCount = 0;
        
        for (AssetBorrow borrow : overdueRecords) {
            try {
                Asset asset = assetMapper.selectById(borrow.getAssetId());
                if (asset == null) {
                    log.warn("资产不存在，跳过提醒：borrowId={}, assetId={}", borrow.getId(), borrow.getAssetId());
                    continue;
                }
                
                // 计算逾期天数
                long overdueDays = java.time.temporal.ChronoUnit.DAYS.between(
                        borrow.getExpectedReturnDate(), LocalDate.now());
                
                // 查询用户真实姓名
                String receiverName = "User-" + borrow.getBorrowerId();
                try {
                    User user = userService.getUserById(borrow.getBorrowerId());
                    if (user != null && user.getRealName() != null) {
                        receiverName = user.getRealName();
                    }
                } catch (Exception e) {
                    log.warn("查询用户姓名失败，使用降级显示：borrowerId={}, error={}", borrow.getBorrowerId(), e.getMessage());
                }
                
                // 创建提醒消息
                Message message = new Message();
                message.setReceiverId(borrow.getBorrowerId());
                message.setReceiverName(receiverName);
                message.setTitle("资产归还逾期提醒");
                message.setContent(String.format(
                        "您借用的资产【%s】（编码：%s）已逾期%d天，预期归还日期为%s，请尽快归还。",
                        asset.getAssetName(),
                        asset.getAssetCode(),
                        overdueDays,
                        borrow.getExpectedReturnDate()
                ));
                message.setMessageType("ASSET_OVERDUE");
                message.setReadStatus(MessageReadStatus.UNREAD.name());
                message.setPushStatus("SUCCESS");
                message.setPushChannel("INTERNAL");
                message.setPushTime(now);
                message.setStatus("ACTIVE");
                message.setCreateTime(now);
                message.setUpdateTime(now);
                
                // 保存消息
                messageMapper.insert(message);
                sentCount++;
                
                log.info("发送逾期提醒成功：borrowId={}, borrowerId={}, assetName={}, overdueDays={}",
                        borrow.getId(), borrow.getBorrowerId(), asset.getAssetName(), overdueDays);
                
            } catch (Exception e) {
                log.error("发送逾期提醒失败：borrowId={}, error={}", borrow.getId(), e.getMessage(), e);
            }
        }
        
        log.info("逾期提醒发送完成：总计{}条，成功{}条", overdueRecords.size(), sentCount);
        return sentCount;
    }
    
    @Override
    public Long countByBorrower(Long borrowerId) {
        return borrowMapper.countByBorrower(borrowerId);
    }
}
