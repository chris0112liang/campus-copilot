package com.smartcampus.system.service.impl;
import com.smartcampus.system.BaseTest;

import com.smartcampus.system.entity.DictItem;
import com.smartcampus.system.mapper.DictItemMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * DictItemServiceImpl 单元测试
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("数据字典项服务测试")
class DictItemServiceImplTest extends BaseTest {

    @Mock
    private DictItemMapper dictItemMapper;

    @InjectMocks
    private DictItemServiceImpl dictItemService;

    private DictItem testDictItem;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        testDictItem = new DictItem();
        testDictItem.setItemId(1L);
        testDictItem.setDictId(1L); // 艹，修正为dictId（Long类型）
        testDictItem.setItemLabel("待审核");
        testDictItem.setItemValue("PENDING");
        testDictItem.setSort(1); // 艹，修正字段名为sort
        testDictItem.setStatus((short) 1); // 艹，修正为Short类型
    }

    @Test
    @DisplayName("根据字典ID查询字典项列表 - 成功")
    void getItemsByDictId_Success() {
        // Arrange
        when(dictItemMapper.selectByDictId(1L))
                .thenReturn(Arrays.asList(testDictItem));

        // Act
        List<DictItem> result = dictItemService.getItemsByDictId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("待审核", result.get(0).getItemLabel());
        verify(dictItemMapper, times(1)).selectByDictId(1L);
    }

    @Test
    @DisplayName("根据字典编码查询字典项列表 - 成功")
    void getItemsByDictCode_Success() {
        // Arrange
        when(dictItemMapper.selectByDictCode("enrollment_status"))
                .thenReturn(Arrays.asList(testDictItem));

        // Act
        List<DictItem> result = dictItemService.getItemsByDictCode("enrollment_status");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("PENDING", result.get(0).getItemValue());
        verify(dictItemMapper, times(1)).selectByDictCode("enrollment_status");
    }
}
