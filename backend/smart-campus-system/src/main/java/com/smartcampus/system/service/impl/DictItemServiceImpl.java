package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.system.entity.Dict;
import com.smartcampus.system.entity.DictItem;
import com.smartcampus.system.mapper.DictItemMapper;
import com.smartcampus.system.mapper.DictMapper;
import com.smartcampus.system.service.DictItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 数据字典项Service实现
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictItemServiceImpl extends ServiceImpl<DictItemMapper, DictItem> implements DictItemService {

    private final DictItemMapper dictItemMapper;
    private final DictMapper dictMapper;

    /**
     * 根据字典ID查询字典项列表
     *
     * @param dictId 字典ID
     * @return 字典项列表
     */
    @Override
    public List<DictItem> getItemsByDictId(Long dictId) {
        log.debug("查询字典项列表，dictId={}", dictId);
        return dictItemMapper.selectByDictId(dictId);
    }

    /**
     * 根据字典编码查询字典项列表
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    @Override
    public List<DictItem> getItemsByDictCode(String dictCode) {
        log.debug("查询字典项列表，dictCode={}", dictCode);
        return dictItemMapper.selectByDictCode(dictCode);
    }

    /**
     * 创建字典项（清除缓存）
     *
     * @param dictItem 字典项对象
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "dict", allEntries = true)
    public boolean createDictItem(DictItem dictItem) {
        // 校验字典是否存在
        Dict dict = dictMapper.selectById(dictItem.getDictId());
        if (dict == null) {
            log.warn("字典不存在，dictId={}", dictItem.getDictId());
            throw new BusinessException(ErrorCode.DICT_NOT_FOUND);
        }

        log.info("创建字典项，dictId={}, itemValue={}, itemLabel={}",
                dictItem.getDictId(), dictItem.getItemValue(), dictItem.getItemLabel());
        boolean result = save(dictItem);
        if (result) {
            log.info("字典项创建成功，itemId={}, 已清除所有字典缓存", dictItem.getItemId());
        }
        return result;
    }

    /**
     * 更新字典项（清除缓存）
     *
     * @param dictItem 字典项对象
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "dict", allEntries = true)
    public boolean updateDictItem(DictItem dictItem) {
        log.info("更新字典项，itemId={}, itemValue={}", dictItem.getItemId(), dictItem.getItemValue());
        boolean result = updateById(dictItem);
        if (result) {
            log.info("字典项更新成功，已清除所有字典缓存");
        }
        return result;
    }

    /**
     * 删除字典项（清除缓存）
     *
     * @param itemId 字典项ID
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "dict", allEntries = true)
    public boolean deleteDictItem(Long itemId) {
        log.info("删除字典项，itemId={}", itemId);
        boolean result = removeById(itemId);
        if (result) {
            log.info("字典项删除成功，已清除所有字典缓存");
        }
        return result;
    }

    /**
     * 批量删除字典项（清除缓存）
     *
     * @param itemIds 字典项ID列表
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "dict", allEntries = true)
    public boolean batchDeleteDictItems(List<Long> itemIds) {
        log.info("批量删除字典项，itemIds={}", itemIds);
        boolean result = removeByIds(itemIds);
        if (result) {
            log.info("批量删除字典项成功，共删除{}个，已清除所有字典缓存", itemIds.size());
        }
        return result;
    }
}
