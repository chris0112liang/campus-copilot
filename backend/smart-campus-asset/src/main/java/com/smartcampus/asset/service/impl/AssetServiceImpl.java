package com.smartcampus.asset.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.dto.AssetCreateDTO;
import com.smartcampus.asset.dto.AssetImportResultDTO;
import com.smartcampus.asset.dto.AssetQueryDTO;
import com.smartcampus.asset.dto.AssetUpdateDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.enums.AssetCategory;
import com.smartcampus.asset.enums.AssetStatus;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.asset.service.AssetService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 资产服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssetServiceImpl implements AssetService {
    
    private final AssetMapper assetMapper;
    private final FileService fileService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAsset(AssetCreateDTO createDTO) {
        // 检查资产编码是否重复
        Asset existing = assetMapper.selectByAssetCode(createDTO.getAssetCode());
        if (existing != null) {
            throw new BusinessException("资产编码已存在");
        }
        
        // 创建资产
        Asset asset = new Asset();
        asset.setAssetName(createDTO.getAssetName());
        asset.setAssetCode(createDTO.getAssetCode());
        asset.setCategory(createDTO.getCategory());
        asset.setSpecification(createDTO.getSpecification());
        asset.setUnit(createDTO.getUnit());
        asset.setQuantity(createDTO.getQuantity());
        asset.setUnitPrice(createDTO.getUnitPrice());
        asset.setTotalPrice(createDTO.getTotalPrice());
        asset.setPurchaseDate(createDTO.getPurchaseDate());
        asset.setSupplier(createDTO.getSupplier());
        asset.setDepartmentId(createDTO.getDepartmentId());
        asset.setLocation(createDTO.getLocation());
        asset.setStatus(AssetStatus.IDLE);
        asset.setServiceLife(createDTO.getServiceLife());
        asset.setRemark(createDTO.getRemark());
        
        assetMapper.insert(asset);
        return asset.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAsset(Long id, AssetUpdateDTO updateDTO) {
        // 检查资产是否存在
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        
        // 更新资产信息
        if (updateDTO.getAssetName() != null) {
            asset.setAssetName(updateDTO.getAssetName());
        }
        if (updateDTO.getSpecification() != null) {
            asset.setSpecification(updateDTO.getSpecification());
        }
        if (updateDTO.getLocation() != null) {
            asset.setLocation(updateDTO.getLocation());
        }
        if (updateDTO.getDepartmentId() != null) {
            asset.setDepartmentId(updateDTO.getDepartmentId());
        }
        if (updateDTO.getUnitPrice() != null) {
            asset.setUnitPrice(updateDTO.getUnitPrice());
        }
        if (updateDTO.getTotalPrice() != null) {
            asset.setTotalPrice(updateDTO.getTotalPrice());
        }
        if (updateDTO.getRemark() != null) {
            asset.setRemark(updateDTO.getRemark());
        }
        
        assetMapper.updateById(asset);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAsset(Long id) {
        // 检查资产是否存在
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        
        // 在用状态的资产不允许删除
        if (asset.getStatus() == AssetStatus.IN_USE) {
            throw new BusinessException("在用状态的资产不允许删除");
        }
        
        assetMapper.deleteById(id);
    }
    
    @Override
    public Asset getAssetById(Long id) {
        Asset asset = assetMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException("资产不存在");
        }
        return asset;
    }
    
    @Override
    public IPage<Asset> queryAssets(Page<Asset> page, AssetQueryDTO queryDTO) {
        return assetMapper.selectByPage(page, queryDTO);
    }
    
    @Override
    public Long countByCategory(AssetCategory category) {
        return assetMapper.countByCategory(category);
    }
    
    @Override
    public List<Asset> exportAssets(AssetQueryDTO queryDTO) {
        return assetMapper.selectByQuery(queryDTO);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssetImportResultDTO importAssets(MultipartFile file) {
        AssetImportResultDTO result = new AssetImportResultDTO();
        
        // 1. 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".csv")) {
            throw new BusinessException("仅支持CSV格式文件");
        }
        
        // 2. 验证文件内容
        if (file.isEmpty()) {
            throw new BusinessException("文件内容为空");
        }
        
        try {
            // 3. 先解析CSV文件（必须在上传文件之前，因为上传会消耗流）
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
            
            // 读取表头
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new BusinessException("CSV文件格式错误：缺少表头");
            }
            
            // 验证表头格式
            String[] actualHeaders = headerLine.split(",");
            
            if (actualHeaders.length < 3) {
                throw new BusinessException("CSV文件格式错误：表头字段不完整");
            }
            
            // 5. 逐行读取数据并导入
            String line;
            int rowNumber = 2; // 从第2行开始（第1行是表头）
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            while ((line = reader.readLine()) != null) {
                // 跳过空行
                if (line.trim().isEmpty()) {
                    rowNumber++;
                    continue;
                }
                
                result.incrementTotal();
                
                try {
                    String[] fields = line.split(",", -1); // -1保留空字符串
                    
                    // 验证必填字段
                    if (fields.length < 3) {
                        result.addError(String.format("第%d行：数据字段不完整", rowNumber));
                        rowNumber++;
                        continue;
                    }
                    
                    String assetName = fields[0].trim();
                    String assetCode = fields[1].trim();
                    String categoryStr = fields[2].trim();
                    
                    if (!StringUtils.hasText(assetName)) {
                        result.addError(String.format("第%d行：资产名称不能为空", rowNumber));
                        rowNumber++;
                        continue;
                    }
                    
                    if (!StringUtils.hasText(assetCode)) {
                        result.addError(String.format("第%d行：资产编码不能为空", rowNumber));
                        rowNumber++;
                        continue;
                    }
                    
                    // 解析资产分类
                    AssetCategory category;
                    try {
                        category = AssetCategory.valueOf(categoryStr);
                    } catch (IllegalArgumentException e) {
                        result.addError(String.format("第%d行：资产分类无效（%s）", rowNumber, categoryStr));
                        rowNumber++;
                        continue;
                    }
                    
                    // 创建资产对象
                    Asset asset = new Asset();
                    asset.setAssetName(assetName);
                    asset.setAssetCode(assetCode);
                    asset.setCategory(category);
                    asset.setStatus(AssetStatus.IDLE);
                    
                    // 解析可选字段
                    if (fields.length > 3 && StringUtils.hasText(fields[3])) {
                        asset.setSpecification(fields[3].trim());
                    }
                    if (fields.length > 4 && StringUtils.hasText(fields[4])) {
                        asset.setUnit(fields[4].trim());
                    }
                    if (fields.length > 5 && StringUtils.hasText(fields[5])) {
                        try {
                            asset.setQuantity(Integer.parseInt(fields[5].trim()));
                        } catch (NumberFormatException e) {
                            log.warn("第{}行：数量格式错误，使用默认值1", rowNumber);
                            asset.setQuantity(1);
                        }
                    } else {
                        asset.setQuantity(1);
                    }
                    if (fields.length > 6 && StringUtils.hasText(fields[6])) {
                        try {
                            asset.setUnitPrice(new BigDecimal(fields[6].trim()));
                        } catch (NumberFormatException e) {
                            log.warn("第{}行：单价格式错误", rowNumber);
                        }
                    }
                    if (fields.length > 7 && StringUtils.hasText(fields[7])) {
                        try {
                            asset.setTotalPrice(new BigDecimal(fields[7].trim()));
                        } catch (NumberFormatException e) {
                            log.warn("第{}行：总价格式错误", rowNumber);
                        }
                    }
                    if (fields.length > 8 && StringUtils.hasText(fields[8])) {
                        try {
                            asset.setPurchaseDate(LocalDate.parse(fields[8].trim(), dateFormatter));
                        } catch (Exception e) {
                            log.warn("第{}行：采购日期格式错误", rowNumber);
                        }
                    }
                    if (fields.length > 9 && StringUtils.hasText(fields[9])) {
                        asset.setSupplier(fields[9].trim());
                    }
                    if (fields.length > 10 && StringUtils.hasText(fields[10])) {
                        asset.setLocation(fields[10].trim());
                    }
                    if (fields.length > 11 && StringUtils.hasText(fields[11])) {
                        try {
                            asset.setServiceLife(Integer.parseInt(fields[11].trim()));
                        } catch (NumberFormatException e) {
                            log.warn("第{}行：使用年限格式错误", rowNumber);
                        }
                    }
                    if (fields.length > 12 && StringUtils.hasText(fields[12])) {
                        asset.setRemark(fields[12].trim());
                    }
                    
                    // 插入数据库
                    assetMapper.insert(asset);
                    result.incrementSuccess();
                    
                } catch (Exception e) {
                    log.error("第{}行导入失败：{}", rowNumber, e.getMessage(), e);
                    result.addError(String.format("第%d行：导入失败（%s）", rowNumber, e.getMessage()));
                }
                
                rowNumber++;
            }
            
            reader.close();
            
            log.info("资产导入完成：总数={}, 成功={}, 失败={}", 
                    result.getTotalCount(), result.getSuccessCount(), result.getFailureCount());
            
            // 4. 导入完成后上传文件到file服务（记录备份）
            try {
                FileInfo fileInfo = fileService.uploadFile(file, "ASSET_IMPORT", null);
                result.setFileId(fileInfo.getId());
            } catch (Exception e) {
                log.warn("文件上传失败，但数据已导入成功：{}", e.getMessage());
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("资产导入失败：{}", e.getMessage(), e);
            throw new BusinessException("资产导入失败：" + e.getMessage());
        }
    }
}
