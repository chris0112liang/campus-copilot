package com.smartcampus.system.service.impl;
import com.smartcampus.system.BaseTest;

import com.smartcampus.common.util.common.SemesterUtils;
import com.smartcampus.system.entity.Dict;
import com.smartcampus.system.entity.DictItem;
import com.smartcampus.system.mapper.DictItemMapper;
import com.smartcampus.system.mapper.DictMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * SemesterServiceImpl 单元测试
 *
 * 艹，这个SB学期Service测试数据字典查询和自动计算降级逻辑
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("学期管理服务测试")
class SemesterServiceImplTest extends BaseTest {

    @Mock
    private DictMapper dictMapper;

    @Mock
    private DictItemMapper dictItemMapper;

    @InjectMocks
    private SemesterServiceImpl semesterService;

    private Dict testDict;
    private DictItem testDictItem;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 艹，准备字典类型数据
        testDict = new Dict();
        testDict.setDictId(1L);
        testDict.setDictCode(SemesterUtils.DICT_TYPE_SEMESTER);
        testDict.setDictName("系统学期配置");
        testDict.setStatus((short) 1);

        // 艹，准备字典项数据
        testDictItem = new DictItem();
        testDictItem.setItemId(10L);
        testDictItem.setDictId(1L);
        testDictItem.setItemValue(SemesterUtils.DICT_ITEM_CURRENT_SEMESTER);
        testDictItem.setItemLabel("2025-1");
        testDictItem.setItemLabelEn("Current Semester");
        testDictItem.setStatus((short) 1);
    }

    @Test
    @DisplayName("获取当前学期 - 从数据字典获取成功")
    void getCurrentSemester_fromDatabase_success() {
        // Given - 模拟数据库有配置
        when(dictMapper.selectOne(any())).thenReturn(testDict);
        when(dictItemMapper.selectOne(any())).thenReturn(testDictItem);

        // When
        String semester = semesterService.getCurrentSemester();

        // Then
        assertEquals("2025-1", semester, "艹，应该从数据字典获取学期");
        verify(dictMapper, times(1)).selectOne(any());
        verify(dictItemMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("获取当前学期 - 字典类型不存在，降级到计算值")
    void getCurrentSemester_dictNotExist_fallbackToCalculation() {
        // Given - 模拟字典类型不存在
        when(dictMapper.selectOne(any())).thenReturn(null);

        // When
        String semester = semesterService.getCurrentSemester();

        // Then - 应该使用计算值
        assertNotNull(semester, "艹，降级后应该返回计算值");
        assertTrue(SemesterUtils.isValidSemester(semester), "艹，返回的学期格式必须正确");
        verify(dictMapper, times(1)).selectOne(any());
        verify(dictItemMapper, never()).selectOne(any());
    }

    @Test
    @DisplayName("获取当前学期 - 字典项不存在，降级到计算值")
    void getCurrentSemester_dictItemNotExist_fallbackToCalculation() {
        // Given - 字典类型存在，但字典项不存在
        when(dictMapper.selectOne(any())).thenReturn(testDict);
        when(dictItemMapper.selectOne(any())).thenReturn(null);

        // When
        String semester = semesterService.getCurrentSemester();

        // Then - 应该使用计算值
        assertNotNull(semester, "艹，降级后应该返回计算值");
        assertTrue(SemesterUtils.isValidSemester(semester), "艹，返回的学期格式必须正确");
        verify(dictMapper, times(1)).selectOne(any());
        verify(dictItemMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("获取当前学期 - 字典项格式不正确，降级到计算值")
    void getCurrentSemester_invalidFormat_fallbackToCalculation() {
        // Given - 字典项存在但格式不正确
        testDictItem.setItemLabel("invalid-format");
        when(dictMapper.selectOne(any())).thenReturn(testDict);
        when(dictItemMapper.selectOne(any())).thenReturn(testDictItem);

        // When
        String semester = semesterService.getCurrentSemester();

        // Then - 应该使用计算值
        assertNotNull(semester, "艹，降级后应该返回计算值");
        assertTrue(SemesterUtils.isValidSemester(semester), "艹，返回的学期格式必须正确");
    }

    @Test
    @DisplayName("获取当前学期 - 数据库异常，降级到计算值")
    void getCurrentSemester_databaseException_fallbackToCalculation() {
        // Given - 模拟数据库异常
        when(dictMapper.selectOne(any()))
                .thenThrow(new RuntimeException("艹，数据库连接失败"));

        // When
        String semester = semesterService.getCurrentSemester();

        // Then - 应该使用计算值，不抛异常
        assertNotNull(semester, "艹，异常后应该降级返回计算值");
        assertTrue(SemesterUtils.isValidSemester(semester), "艹，返回的学期格式必须正确");
    }

    @Test
    @DisplayName("获取当前学期（缓存） - 调用底层方法")
    void getCurrentSemesterCached_callsGetCurrentSemester() {
        // Given
        when(dictMapper.selectOne(any())).thenReturn(testDict);
        when(dictItemMapper.selectOne(any())).thenReturn(testDictItem);

        // When
        String semester = semesterService.getCurrentSemesterCached();

        // Then
        assertEquals("2025-1", semester);
        verify(dictMapper, times(1)).selectOne(any());
    }

    @Test
    @DisplayName("设置当前学期 - 字典类型和字典项都不存在，自动创建")
    void setCurrentSemester_createBoth_success() {
        // Given - 字典类型和字典项都不存在
        when(dictMapper.selectOne(any())).thenReturn(null);
        when(dictMapper.insert(any(Dict.class))).thenAnswer(invocation -> {
            Dict dict = invocation.getArgument(0);
            dict.setDictId(100L);
            return 1;
        });
        when(dictItemMapper.selectOne(any())).thenReturn(null);
        when(dictItemMapper.insert(any(DictItem.class))).thenReturn(1);

        // When
        semesterService.setCurrentSemester("2025-2");

        // Then
        verify(dictMapper, times(1)).insert(any(Dict.class));
        verify(dictItemMapper, times(1)).insert(any(DictItem.class));

        // 验证插入的字典类型
        ArgumentCaptor<Dict> dictCaptor = ArgumentCaptor.forClass(Dict.class);
        verify(dictMapper).insert(dictCaptor.capture());
        assertEquals(SemesterUtils.DICT_TYPE_SEMESTER, dictCaptor.getValue().getDictCode());
        assertEquals("系统学期配置", dictCaptor.getValue().getDictName());

        // 验证插入的字典项
        ArgumentCaptor<DictItem> itemCaptor = ArgumentCaptor.forClass(DictItem.class);
        verify(dictItemMapper).insert(itemCaptor.capture());
        assertEquals("2025-2", itemCaptor.getValue().getItemLabel());
        assertEquals(SemesterUtils.DICT_ITEM_CURRENT_SEMESTER, itemCaptor.getValue().getItemValue());
    }

    @Test
    @DisplayName("设置当前学期 - 字典类型存在，字典项不存在，创建字典项")
    void setCurrentSemester_dictExists_createItem_success() {
        // Given - 字典类型存在，字典项不存在
        when(dictMapper.selectOne(any())).thenReturn(testDict);
        when(dictItemMapper.selectOne(any())).thenReturn(null);
        when(dictItemMapper.insert(any(DictItem.class))).thenReturn(1);

        // When
        semesterService.setCurrentSemester("2026-1");

        // Then
        verify(dictMapper, never()).insert(any(Dict.class));
        verify(dictItemMapper, times(1)).insert(any(DictItem.class));

        ArgumentCaptor<DictItem> captor = ArgumentCaptor.forClass(DictItem.class);
        verify(dictItemMapper).insert(captor.capture());
        assertEquals("2026-1", captor.getValue().getItemLabel());
    }

    @Test
    @DisplayName("设置当前学期 - 字典项存在，更新字典项")
    void setCurrentSemester_itemExists_updateItem_success() {
        // Given - 字典类型和字典项都存在
        when(dictMapper.selectOne(any())).thenReturn(testDict);
        when(dictItemMapper.selectOne(any())).thenReturn(testDictItem);
        when(dictItemMapper.updateById(any(DictItem.class))).thenReturn(1);

        // When
        semesterService.setCurrentSemester("2025-2");

        // Then
        verify(dictMapper, never()).insert(any(Dict.class));
        verify(dictItemMapper, never()).insert(any(DictItem.class));
        verify(dictItemMapper, times(1)).updateById(any(DictItem.class));

        ArgumentCaptor<DictItem> captor = ArgumentCaptor.forClass(DictItem.class);
        verify(dictItemMapper).updateById(captor.capture());
        assertEquals("2025-2", captor.getValue().getItemLabel());
    }

    @Test
    @DisplayName("设置当前学期 - 学期格式不正确，抛出异常")
    void setCurrentSemester_invalidFormat_throwsException() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> semesterService.setCurrentSemester("invalid-format"),
                "艹，格式不正确应该抛出异常"
        );

        assertTrue(exception.getMessage().contains("学期格式不正确"));
        verify(dictMapper, never()).selectOne(any());
        verify(dictItemMapper, never()).insert(any(DictItem.class));
    }

    @Test
    @DisplayName("设置当前学期 - 学期为空，抛出异常")
    void setCurrentSemester_nullSemester_throwsException() {
        // When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> semesterService.setCurrentSemester(null),
                "艹，空学期应该抛出异常"
        );
    }

    @Test
    @DisplayName("设置当前学期 - 学期范围错误（不是1或2），抛出异常")
    void setCurrentSemester_invalidTerm_throwsException() {
        // When & Then - 学期只能是1或2
        assertThrows(
                IllegalArgumentException.class,
                () -> semesterService.setCurrentSemester("2025-3"),
                "艹，学期只能是1或2"
        );
    }

    @Test
    @DisplayName("设置当前学期 - 数据库异常，抛出RuntimeException")
    void setCurrentSemester_databaseException_throwsRuntimeException() {
        // Given - 模拟数据库异常
        when(dictMapper.selectOne(any()))
                .thenThrow(new RuntimeException("艹，数据库炸了"));

        // When & Then
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> semesterService.setCurrentSemester("2025-1"),
                "艹，数据库异常应该抛出RuntimeException"
        );

        assertTrue(exception.getMessage().contains("设置当前学期失败"));
    }

    @Test
    @DisplayName("刷新缓存 - 执行成功")
    void refreshCache_success() {
        // When & Then - 只是清除缓存，不抛异常即可
        assertDoesNotThrow(() -> semesterService.refreshCache(),
                "艹，刷新缓存不应该抛异常");
    }

    @Test
    @DisplayName("设置当前学期 - 春季学期")
    void setCurrentSemester_springSemester_success() {
        // Given
        when(dictMapper.selectOne(any())).thenReturn(testDict);
        when(dictItemMapper.selectOne(any())).thenReturn(testDictItem);
        when(dictItemMapper.updateById(any(DictItem.class))).thenReturn(1);

        // When
        semesterService.setCurrentSemester("2025-2");

        // Then
        ArgumentCaptor<DictItem> captor = ArgumentCaptor.forClass(DictItem.class);
        verify(dictItemMapper).updateById(captor.capture());
        assertEquals("2025-2", captor.getValue().getItemLabel(), "艹，春季学期应该是2025-2");
    }

    @Test
    @DisplayName("设置当前学期 - 秋季学期")
    void setCurrentSemester_autumnSemester_success() {
        // Given
        when(dictMapper.selectOne(any())).thenReturn(testDict);
        when(dictItemMapper.selectOne(any())).thenReturn(testDictItem);
        when(dictItemMapper.updateById(any(DictItem.class))).thenReturn(1);

        // When
        semesterService.setCurrentSemester("2025-1");

        // Then
        ArgumentCaptor<DictItem> captor = ArgumentCaptor.forClass(DictItem.class);
        verify(dictItemMapper).updateById(captor.capture());
        assertEquals("2025-1", captor.getValue().getItemLabel(), "艹，秋季学期应该是2025-1");
    }

    @Test
    @DisplayName("获取当前学期 - 字典项状态为禁用，降级到计算值")
    void getCurrentSemester_dictItemDisabled_fallbackToCalculation() {
        // Given - 字典项状态为禁用
        testDict.setStatus((short) 0);
        when(dictMapper.selectOne(any())).thenReturn(testDict);

        // When
        String semester = semesterService.getCurrentSemester();

        // Then - 应该使用计算值
        assertNotNull(semester, "艹，降级后应该返回计算值");
        assertTrue(SemesterUtils.isValidSemester(semester), "艹，返回的学期格式必须正确");
    }
}
