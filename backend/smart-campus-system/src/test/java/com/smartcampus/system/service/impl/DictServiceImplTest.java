package com.smartcampus.system.service.impl;
import com.smartcampus.system.BaseTest;

import com.smartcampus.system.entity.Dict;
import com.smartcampus.system.entity.DictItem;
import com.smartcampus.system.mapper.DictItemMapper;
import com.smartcampus.system.mapper.DictMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * DictServiceImpl 单元测试
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("数据字典服务测试")
class DictServiceImplTest extends BaseTest {

    @Mock
    private DictMapper dictMapper;

    @Mock
    private DictItemMapper dictItemMapper;

    @InjectMocks
    private DictServiceImpl dictService;

    private Dict testDict;
    private DictItem testDictItem;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        testDict = new Dict();
        testDict.setDictId(1L);
        testDict.setDictCode("enrollment_status");
        testDict.setDictName("选课状态");
        testDict.setStatus((short) 1); // 艹，修正为Short类型

        testDictItem = new DictItem();
        testDictItem.setItemId(1L);
        testDictItem.setDictId(1L); // 艹，修正为dictId
        testDictItem.setItemLabel("待审核");
        testDictItem.setItemValue("PENDING");
        testDictItem.setSort(1); // 艹，修正为sort
        testDictItem.setStatus((short) 1); // 艹，修正为Short类型
    }

    @Test
    @DisplayName("根据字典编码获取字典项 - 成功")
    void getDictItems_Success() {
        // Arrange
        when(dictMapper.selectByCode("enrollment_status")).thenReturn(testDict);
        when(dictItemMapper.selectByDictId(1L))
                .thenReturn(Arrays.asList(testDictItem));

        // Act
        List<DictItem> result = dictService.getDictItems("enrollment_status");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("待审核", result.get(0).getItemLabel());
        verify(dictMapper, times(1)).selectByCode("enrollment_status");
        verify(dictItemMapper, times(1)).selectByDictId(1L);
    }

    @Test
    @DisplayName("根据字典编码获取字典项 - 字典不存在")
    void getDictItems_DictNotFound() {
        // Arrange
        when(dictMapper.selectByCode("nonexistent")).thenReturn(null);

        // Act
        List<DictItem> result = dictService.getDictItems("nonexistent");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(dictMapper, times(1)).selectByCode("nonexistent");
        verify(dictItemMapper, never()).selectByDictId(anyLong());
    }

    @Test
    @DisplayName("根据字典编码获取字典项 - 无字典项")
    void getDictItems_EmptyItems() {
        // Arrange
        when(dictMapper.selectByCode("enrollment_status")).thenReturn(testDict);
        when(dictItemMapper.selectByDictId(1L))
                .thenReturn(Collections.emptyList());

        // Act
        List<DictItem> result = dictService.getDictItems("enrollment_status");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("根据字典编码查询字典 - 成功")
    void getByCode_Success() {
        // Arrange
        when(dictMapper.selectByCode("enrollment_status")).thenReturn(testDict);

        // Act
        Dict result = dictService.getByCode("enrollment_status");

        // Assert
        assertNotNull(result);
        assertEquals("选课状态", result.getDictName());
        verify(dictMapper, times(1)).selectByCode("enrollment_status");
    }
}
