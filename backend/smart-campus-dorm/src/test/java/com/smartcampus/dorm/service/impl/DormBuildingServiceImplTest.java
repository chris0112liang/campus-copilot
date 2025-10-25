package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.DormBuildingDTO;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.vo.DormBuildingVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 宿舍楼管理服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍楼管理服务测试")
class DormBuildingServiceImplTest {

    @Mock
    private DormBuildingMapper dormBuildingMapper;

    @InjectMocks
    private DormBuildingServiceImpl dormBuildingService;

    private DormBuildingDTO testDTO;
    private DormBuilding testEntity;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(dormBuildingService, "baseMapper", dormBuildingMapper);
        // 艹，这个SB的MyBatis-Plus需要手动设置baseMapper
        org.springframework.test.util.ReflectionTestUtils.setField(dormBuildingService, "baseMapper", dormBuildingMapper);

        // 准备测试数据
        testDTO = new DormBuildingDTO();
        testDTO.setBuildingName("1号宿舍楼");
        testDTO.setBuildingCode("DORM-001");
        testDTO.setFloorCount(6);
        testDTO.setGender(1); // 1-男生
        testDTO.setManagerName("张三");
        testDTO.setManagerPhone("13800138001");
        testDTO.setStatus(1); // 1-启用

        testEntity = new DormBuilding();
        testEntity.setId(1L);
        testEntity.setBuildingName("1号宿舍楼");
        testEntity.setBuildingCode("DORM-001");
        testEntity.setFloorCount(6);
        testEntity.setGender(1);
        testEntity.setManagerName("张三");
        testEntity.setManagerPhone("13800138001");
        testEntity.setStatus(1);
    }

    @Test
    @DisplayName("新增宿舍楼 - 成功")
    void testAdd_Success() {
        // 准备Mock数据 - 不存在重复宿舍楼
        when(dormBuildingMapper.selectOne(any())).thenReturn(null);
        when(dormBuildingMapper.insert(any(DormBuilding.class))).thenAnswer(invocation -> {
            DormBuilding building = invocation.getArgument(0);
            building.setId(1L);
            return 1;
        });

        // 执行测试
        Long id = dormBuildingService.add(testDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(dormBuildingMapper, times(1)).selectOne(any());
        verify(dormBuildingMapper, times(1)).insert(any(DormBuilding.class));
    }

    @Test
    @DisplayName("新增宿舍楼 - 重复名称校验")
    void testAdd_DuplicateCheck() {
        // 准备Mock数据 - 存在重复宿舍楼
        when(dormBuildingMapper.selectOne(any())).thenReturn(testEntity);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            dormBuildingService.add(testDTO);
        });

        // 验证异常信息
        assertEquals("楼栋编号已存在", exception.getMessage());

        // 验证没有调用insert
        verify(dormBuildingMapper, never()).insert(any(DormBuilding.class));
    }

    @Test
    @DisplayName("修改宿舍楼 - 成功")
    void testModify_Success() {
        // 准备Mock数据
        testDTO.setId(1L);
        when(dormBuildingMapper.selectById(1L)).thenReturn(testEntity);
        when(dormBuildingMapper.selectOne(any())).thenReturn(null); // Mock重复检查返回null
        when(dormBuildingMapper.updateById(any(DormBuilding.class))).thenReturn(1);

        // 修改DTO数据
        testDTO.setManagerName("李四");
        testDTO.setManagerPhone("13900139001");

        // 执行测试
        assertDoesNotThrow(() -> dormBuildingService.modify(testDTO));

        // 验证调用
        verify(dormBuildingMapper, times(1)).selectById(1L);
        verify(dormBuildingMapper, times(1)).selectOne(any());
        verify(dormBuildingMapper, times(1)).updateById(any(DormBuilding.class));
    }

    @Test
    @DisplayName("修改宿舍楼 - 记录不存在")
    void testModify_NotFound() {
        // 准备Mock数据 - 记录不存在
        testDTO.setId(1L);
        when(dormBuildingMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            dormBuildingService.modify(testDTO);
        });

        // 验证异常信息
        assertEquals("宿舍楼不存在", exception.getMessage());

        // 验证没有调用updateById
        verify(dormBuildingMapper, never()).updateById(any(DormBuilding.class));
    }

    @Test
    @DisplayName("删除宿舍楼 - 成功")
    void testRemoveById_Success() {
        // 准备Mock数据
        when(dormBuildingMapper.deleteById(1L)).thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> dormBuildingService.removeById(1L));

        // 验证调用
        verify(dormBuildingMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("根据ID查询宿舍楼 - 成功")
    void testGetVoById_Success() {
        // 准备Mock数据
        when(dormBuildingMapper.selectById(1L)).thenReturn(testEntity);

        // 执行测试
        DormBuildingVO vo = dormBuildingService.getVoById(1L);

        // 验证结果
        assertNotNull(vo);
        assertEquals(1L, vo.getId());
        assertEquals("1号宿舍楼", vo.getBuildingName());
        assertEquals("DORM-001", vo.getBuildingCode());
        assertEquals(6, vo.getFloorCount());

        // 验证调用
        verify(dormBuildingMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID查询宿舍楼 - 记录不存在")
    void testGetVoById_NotFound() {
        // 准备Mock数据 - 记录不存在
        when(dormBuildingMapper.selectById(1L)).thenReturn(null);

        // 执行测试
        DormBuildingVO vo = dormBuildingService.getVoById(1L);

        // 验证结果 - 返回null
        assertNull(vo);
    }

    @Test
    @DisplayName("分页查询宿舍楼 - 成功")
    void testPageQuery_Success() {
        // 准备Mock数据
        Page<DormBuilding> page = new Page<>(1, 10);
        List<DormBuilding> records = Arrays.asList(testEntity);
        page.setRecords(records);
        page.setTotal(1);

        when(dormBuildingMapper.selectPage(any(), any()))
                .thenReturn(page);

        // 执行测试
        PageResult<DormBuildingVO> voPage = dormBuildingService.pageQuery(new Page<>(1, 10));

        // 验证结果
        assertNotNull(voPage);
        assertEquals(1, voPage.getTotal());
        assertEquals(1, voPage.getRecords().size());
        assertEquals("1号宿舍楼", voPage.getRecords().get(0).getBuildingName());

        // 验证调用
        verify(dormBuildingMapper, times(1)).selectPage(any(), any());
    }
}
