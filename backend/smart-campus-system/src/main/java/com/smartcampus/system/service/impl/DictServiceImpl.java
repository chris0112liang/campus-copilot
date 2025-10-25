package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.system.entity.Dict;
import com.smartcampus.system.entity.DictItem;
import com.smartcampus.system.mapper.DictItemMapper;
import com.smartcampus.system.mapper.DictMapper;
import com.smartcampus.system.service.DictService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * 数据字典Service实现
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictServiceImpl extends ServiceImpl<DictMapper, Dict> implements DictService {

    private final DictMapper dictMapper;
    private final DictItemMapper dictItemMapper;

    /**
     * 根据字典编码获取字典项（带缓存）
     * 缓存Key格式：dict:字典编码
     * 缓存过期时间：24小时（在application.yml中配置）
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    @Override
    @Cacheable(value = "dict", key = "#dictCode")
    public List<DictItem> getDictItems(String dictCode) {
        log.debug("从数据库查询字典项，dictCode={}", dictCode);

        // 根据字典编码查询字典
        Dict dict = dictMapper.selectByCode(dictCode);
        if (dict == null) {
            log.warn("字典不存在，dictCode={}", dictCode);
            return Collections.emptyList();
        }

        // 查询字典项列表
        List<DictItem> items = dictItemMapper.selectByDictId(dict.getDictId());
        log.debug("查询到{}个字典项，dictCode={}", items.size(), dictCode);

        return items;
    }

    /**
     * 刷新字典缓存
     *
     * @param dictCode 字典编码
     */
    @Override
    @CacheEvict(value = "dict", key = "#dictCode")
    public void refreshCache(String dictCode) {
        log.info("清除字典缓存，dictCode={}", dictCode);
    }

    /**
     * 创建字典（清除所有缓存）
     *
     * @param dict 字典对象
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "dict", allEntries = true)
    public boolean createDict(Dict dict) {
        log.info("创建字典，dictCode={}, dictName={}", dict.getDictCode(), dict.getDictName());
        boolean result = save(dict);
        if (result) {
            log.info("字典创建成功，dictId={}", dict.getDictId());
        }
        return result;
    }

    /**
     * 更新字典（清除所有缓存）
     *
     * @param dict 字典对象
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "dict", allEntries = true)
    public boolean updateDict(Dict dict) {
        log.info("更新字典，dictId={}, dictCode={}", dict.getDictId(), dict.getDictCode());
        boolean result = updateById(dict);
        if (result) {
            log.info("字典更新成功");
        }
        return result;
    }

    /**
     * 删除字典（清除所有缓存，级联删除字典项）
     *
     * @param dictId 字典ID
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "dict", allEntries = true)
    public boolean deleteDict(Long dictId) {
        log.info("删除字典，dictId={}", dictId);
        // MyBatis-Plus的removeById会触发数据库的ON DELETE CASCADE
        boolean result = removeById(dictId);
        if (result) {
            log.info("字典删除成功，关联的字典项已级联删除");
        }
        return result;
    }

    /**
     * 根据字典编码查询字典
     *
     * @param dictCode 字典编码
     * @return 字典对象
     */
    @Override
    public Dict getByCode(String dictCode) {
        return dictMapper.selectByCode(dictCode);
    }
}
