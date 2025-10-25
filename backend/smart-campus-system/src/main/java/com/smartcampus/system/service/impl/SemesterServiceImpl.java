package com.smartcampus.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.util.common.SemesterUtils;
import com.smartcampus.system.entity.Dict;
import com.smartcampus.system.entity.DictItem;
import com.smartcampus.system.mapper.DictItemMapper;
import com.smartcampus.system.mapper.DictMapper;
import com.smartcampus.system.service.SemesterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 学期管理Service实现类
 *
 * 优先从数据字典（sys_dict + sys_dict_item）获取当前学期配置，
 * 如果数据库未配置，则使用SemesterUtils自动计算（降级机制）
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SemesterServiceImpl implements SemesterService {

    private final DictMapper dictMapper;
    private final DictItemMapper dictItemMapper;

    @Override
    @Cacheable(value = "semester", key = "'current'")
    public String getCurrentSemesterCached() {
        return getCurrentSemester();
    }

    @Override
    public String getCurrentSemester() {
        try {
            // 1. 查询字典类型
            LambdaQueryWrapper<Dict> dictQuery = new LambdaQueryWrapper<>();
            dictQuery.eq(Dict::getDictCode, SemesterUtils.DICT_TYPE_SEMESTER)
                    .eq(Dict::getStatus, 1); // 启用状态
            Dict dict = dictMapper.selectOne(dictQuery);

            if (dict == null) {
                log.warn("数据字典未配置学期类型：{}，使用计算值", SemesterUtils.DICT_TYPE_SEMESTER);
                return SemesterUtils.calculateCurrentSemester();
            }

            // 2. 查询当前学期字典项
            LambdaQueryWrapper<DictItem> itemQuery = new LambdaQueryWrapper<>();
            itemQuery.eq(DictItem::getDictId, dict.getDictId())
                    .eq(DictItem::getItemValue, SemesterUtils.DICT_ITEM_CURRENT_SEMESTER)
                    .eq(DictItem::getStatus, 1); // 启用状态
            DictItem item = dictItemMapper.selectOne(itemQuery);

            if (item == null) {
                log.warn("数据字典未配置当前学期项，使用计算值");
                return SemesterUtils.calculateCurrentSemester();
            }

            // 3. 验证学期格式
            String semester = item.getItemLabel();
            if (SemesterUtils.isValidSemester(semester)) {
                log.debug("从数据字典获取当前学期：{}", semester);
                return semester;
            } else {
                log.warn("数据字典学期格式不正确：{}，使用计算值", semester);
                return SemesterUtils.calculateCurrentSemester();
            }

        } catch (Exception e) {
            log.error("获取当前学期失败，使用计算值", e);
            return SemesterUtils.calculateCurrentSemester();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "semester", key = "'current'")
    public void setCurrentSemester(String semester) {
        // 验证学期格式
        if (!SemesterUtils.isValidSemester(semester)) {
            throw new IllegalArgumentException("学期格式不正确，应为：年份-学期（如：2025-1）");
        }

        try {
            // 1. 查找或创建字典类型
            LambdaQueryWrapper<Dict> dictQuery = new LambdaQueryWrapper<>();
            dictQuery.eq(Dict::getDictCode, SemesterUtils.DICT_TYPE_SEMESTER);
            Dict dict = dictMapper.selectOne(dictQuery);

            if (dict == null) {
                // 创建字典类型
                dict = new Dict();
                dict.setDictCode(SemesterUtils.DICT_TYPE_SEMESTER);
                dict.setDictName("系统学期配置");
                dict.setRemark("系统当前学期配置，用于各模块获取当前学期");
                dict.setSort(1);
                dict.setStatus((short) 1);
                dictMapper.insert(dict);
                log.info("创建学期字典类型：{}", SemesterUtils.DICT_TYPE_SEMESTER);
            }

            // 2. 查找或创建字典项
            LambdaQueryWrapper<DictItem> itemQuery = new LambdaQueryWrapper<>();
            itemQuery.eq(DictItem::getDictId, dict.getDictId())
                    .eq(DictItem::getItemValue, SemesterUtils.DICT_ITEM_CURRENT_SEMESTER);
            DictItem item = dictItemMapper.selectOne(itemQuery);

            if (item == null) {
                // 创建字典项
                item = new DictItem();
                item.setDictId(dict.getDictId());
                item.setItemValue(SemesterUtils.DICT_ITEM_CURRENT_SEMESTER);
                item.setItemLabel(semester);
                item.setItemLabelEn("Current Semester");
                item.setSort(1);
                item.setStatus((short) 1);
                item.setRemark("当前学期");
                dictItemMapper.insert(item);
                log.info("创建当前学期配置：{}", semester);
            } else {
                // 更新字典项
                item.setItemLabel(semester);
                dictItemMapper.updateById(item);
                log.info("更新当前学期配置：{}", semester);
            }

        } catch (Exception e) {
            log.error("设置当前学期失败：{}", semester, e);
            throw new RuntimeException("设置当前学期失败", e);
        }
    }

    @Override
    @CacheEvict(value = "semester", key = "'current'")
    public void refreshCache() {
        log.info("刷新学期缓存");
    }
}
