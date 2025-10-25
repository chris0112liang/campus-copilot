package com.smartcampus.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.system.entity.DictItem;

import java.util.List;

/**
 * 数据字典项Service接口
 *
 * @author BaSui
 * @date 2025-10-10
 */
public interface DictItemService extends IService<DictItem> {

    /**
     * 根据字典ID查询字典项列表
     *
     * @param dictId 字典ID
     * @return 字典项列表
     */
    List<DictItem> getItemsByDictId(Long dictId);

    /**
     * 根据字典编码查询字典项列表
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    List<DictItem> getItemsByDictCode(String dictCode);

    /**
     * 创建字典项（清除缓存）
     *
     * @param dictItem 字典项对象
     * @return 是否成功
     */
    boolean createDictItem(DictItem dictItem);

    /**
     * 更新字典项（清除缓存）
     *
     * @param dictItem 字典项对象
     * @return 是否成功
     */
    boolean updateDictItem(DictItem dictItem);

    /**
     * 删除字典项（清除缓存）
     *
     * @param itemId 字典项ID
     * @return 是否成功
     */
    boolean deleteDictItem(Long itemId);

    /**
     * 批量删除字典项（清除缓存）
     *
     * @param itemIds 字典项ID列表
     * @return 是否成功
     */
    boolean batchDeleteDictItems(List<Long> itemIds);
}
