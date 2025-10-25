package com.smartcampus.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.system.entity.Dict;
import com.smartcampus.system.entity.DictItem;

import java.util.List;

/**
 * 数据字典Service接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface DictService extends IService<Dict> {

    /**
     * 根据字典编码获取字典项（带缓存）
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    List<DictItem> getDictItems(String dictCode);

    /**
     * 刷新字典缓存
     *
     * @param dictCode 字典编码
     */
    void refreshCache(String dictCode);

    /**
     * 创建字典（清除缓存）
     *
     * @param dict 字典对象
     * @return 是否成功
     */
    boolean createDict(Dict dict);

    /**
     * 更新字典（清除缓存）
     *
     * @param dict 字典对象
     * @return 是否成功
     */
    boolean updateDict(Dict dict);

    /**
     * 删除字典（清除缓存）
     *
     * @param dictId 字典ID
     * @return 是否成功
     */
    boolean deleteDict(Long dictId);

    /**
     * 根据字典编码查询字典
     *
     * @param dictCode 字典编码
     * @return 字典对象
     */
    Dict getByCode(String dictCode);
}
