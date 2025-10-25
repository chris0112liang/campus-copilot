package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.dorm.dto.DormRoomDTO;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import com.smartcampus.dorm.vo.DormRoomVO;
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
 * 宿舍房间管理服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍房间管理服务测试")
class DormRoomServiceImplTest {

    @Mock
    private DormRoomMapper dormRoomMapper;

    @Mock
    private DormBuildingMapper dormBuildingMapper;

    @InjectMocks
    private DormRoomServiceImpl dormRoomService;

    private DormRoomDTO testDTO;
    private DormRoom testEntity;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(dormRoomService, "baseMapper", dormRoomMapper);
        // 艹，这个SB的MyBatis-Plus需要手动设置baseMapper
        ReflectionTestUtils.setField(dormRoomService, "baseMapper", dormRoomMapper);

        // 准备测试数据
        testDTO = new DormRoomDTO();
        testDTO.setBuildingId(1L);
        testDTO.setFloor(3);
        testDTO.setRoomNumber("301");
        testDTO.setCapacity(4);
        testDTO.setRoomType("standard");
        testDTO.setFacilities("空调,热水器");
        testDTO.setStatus(1); // 1-可用

        testEntity = new DormRoom();
        testEntity.setId(1L);
        testEntity.setBuildingId(1L);
        testEntity.setFloor(3);
        testEntity.setRoomNumber("301");
        testEntity.setCapacity(4);
        testEntity.setOccupied(0);
        testEntity.setRoomType("standard");
        testEntity.setFacilities("空调,热水器");
        testEntity.setStatus(1);
    }

    @Test
    @DisplayName("新增宿舍房间 - 成功")
    void testAdd_Success() {
        // 准备Mock数据 - 不存在重复房间号
        when(dormRoomMapper.selectCount(any())).thenReturn(0L);
        when(dormRoomMapper.insert(any(DormRoom.class))).thenAnswer(invocation -> {
            DormRoom room = invocation.getArgument(0);
            room.setId(1L);
            return 1;
        });

        // 执行测试
        Long id = dormRoomService.add(testDTO);

        // 验证结果
        assertNotNull(id);
        assertEquals(1L, id);

        // 验证调用
        verify(dormRoomMapper, times(1)).selectCount(any());
        verify(dormRoomMapper, times(1)).insert(any(DormRoom.class));
    }

    @Test
    @DisplayName("新增宿舍房间 - 重复房间号校验")
    void testAdd_DuplicateCheck() {
        // 准备Mock数据 - 存在重复房间号
        when(dormRoomMapper.selectCount(any())).thenReturn(1L);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            dormRoomService.add(testDTO);
        });

        // 验证异常信息
        assertEquals("该宿舍楼已存在该房间号", exception.getMessage());

        // 验证没有调用insert
        verify(dormRoomMapper, never()).insert(any(DormRoom.class));
    }

    @Test
    @DisplayName("修改宿舍房间 - 成功")
    void testModify_Success() {
        // 准备Mock数据
        testDTO.setId(1L);
        when(dormRoomMapper.selectById(1L)).thenReturn(testEntity);
        when(dormRoomMapper.updateById(any(DormRoom.class))).thenReturn(1);

        // 修改DTO数据
        testDTO.setFacilities("空调,热水器,独立卫浴");

        // 执行测试
        assertDoesNotThrow(() -> dormRoomService.modify(testDTO));

        // 验证调用
        verify(dormRoomMapper, times(1)).selectById(1L);
        verify(dormRoomMapper, times(1)).updateById(any(DormRoom.class));
    }

    @Test
    @DisplayName("修改宿舍房间 - 记录不存在")
    void testModify_NotFound() {
        // 准备Mock数据 - 记录不存在
        testDTO.setId(1L);
        when(dormRoomMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            dormRoomService.modify(testDTO);
        });

        // 验证异常信息
        assertEquals("宿舍房间不存在", exception.getMessage());

        // 验证没有调用updateById
        verify(dormRoomMapper, never()).updateById(any(DormRoom.class));
    }

    @Test
    @DisplayName("删除宿舍房间 - 成功")
    void testRemoveById_Success() {
        // 准备Mock数据 - MyBatis-Plus的removeById直接删除
        when(dormRoomMapper.deleteById(1L)).thenReturn(1);

        // 执行测试
        boolean result = dormRoomService.removeById(1L);

        // 验证结果
        assertTrue(result);

        // 验证调用
        verify(dormRoomMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除宿舍房间 - 记录不存在")
    void testRemoveById_NotFound() {
        // 准备Mock数据 - 删除不存在的记录返回0
        when(dormRoomMapper.deleteById(1L)).thenReturn(0);

        // 执行测试 - MyBatis-Plus的removeById不会抛异常
        boolean result = dormRoomService.removeById(1L);

        // 验证结果 - 删除失败返回false
        assertFalse(result);

        // 验证调用
        verify(dormRoomMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("根据ID查询宿舍房间 - 成功")
    void testGetVoById_Success() {
        // 准备Mock数据
        when(dormRoomMapper.selectById(1L)).thenReturn(testEntity);

        // 执行测试
        DormRoomVO vo = dormRoomService.getVoById(1L);

        // 验证结果
        assertNotNull(vo);
        assertEquals(1L, vo.getId());
        assertEquals(3, vo.getFloor());
        assertEquals("301", vo.getRoomNumber());
        assertEquals(4, vo.getCapacity());

        // 验证调用
        verify(dormRoomMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID查询宿舍房间 - 记录不存在")
    void testGetVoById_NotFound() {
        // 准备Mock数据 - 记录不存在
        when(dormRoomMapper.selectById(1L)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            dormRoomService.getVoById(1L);
        });

        // 验证异常信息
        assertEquals("宿舍房间不存在", exception.getMessage());
    }



    @Test
    @DisplayName("分页查询宿舍房间 - 成功")
    void testPageQuery_Success() {
        // 准备Mock数据
        Page<DormRoom> page = new Page<>(1, 10);
        List<DormRoom> records = Arrays.asList(testEntity);
        page.setRecords(records);
        page.setTotal(1);

        when(dormRoomMapper.selectPage(any(), any()))
                .thenReturn(page);

        // 执行测试
        PageResult<DormRoomVO> voPage = dormRoomService.pageQuery(new Page<>(1, 10), 1L);

        // 验证结果
        assertNotNull(voPage);
        assertEquals(1, voPage.getTotal());
        assertEquals(1, voPage.getRecords().size());
        assertEquals("301", voPage.getRecords().get(0).getRoomNumber());

        // 验证调用
        verify(dormRoomMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询可用房间 - 成功")
    void testListAvailableRooms_Success() {
        // 准备测试数据 - 还有空床位的房间
        DormRoom availableRoom = new DormRoom();
        availableRoom.setId(2L);
        availableRoom.setBuildingId(1L);
        availableRoom.setFloor(2);
        availableRoom.setRoomNumber("201");
        availableRoom.setCapacity(4);
        availableRoom.setOccupied(2); // 已住2人，还有空位
        availableRoom.setStatus(1);

        // 准备Mock数据
        when(dormRoomMapper.selectList(any()))
                .thenReturn(Arrays.asList(availableRoom));

        // 执行测试
        List<DormRoomVO> availableRooms = dormRoomService.listAvailableRooms(1L);

        // 验证结果
        assertNotNull(availableRooms);
        assertEquals(1, availableRooms.size());
        assertEquals("201", availableRooms.get(0).getRoomNumber());
        assertEquals(2, availableRooms.get(0).getOccupied());

        // 验证调用
        verify(dormRoomMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("查询可用房间 - 无可用房间")
    void testListAvailableRooms_NoAvailable() {
        // 准备Mock数据 - 空列表
        when(dormRoomMapper.selectList(any()))
                .thenReturn(Arrays.asList());

        // 执行测试
        List<DormRoomVO> availableRooms = dormRoomService.listAvailableRooms(1L);

        // 验证结果 - 应该返回空列表而不是null
        assertNotNull(availableRooms);
        assertEquals(0, availableRooms.size());

        // 验证调用
        verify(dormRoomMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("容量边界测试 - 即将满员")
    void testAdd_CapacityBoundary() {
        // 准备测试数据 - 容量为1的单人间
        testDTO.setCapacity(1);
        testDTO.setRoomNumber("101");

        when(dormRoomMapper.selectCount(any())).thenReturn(0L);
        when(dormRoomMapper.insert(any(DormRoom.class))).thenAnswer(invocation -> {
            DormRoom room = invocation.getArgument(0);
            room.setId(2L);
            return 1;
        });

        // 执行测试
        Long id = dormRoomService.add(testDTO);

        // 验证结果
        assertNotNull(id);
        verify(dormRoomMapper, times(1)).insert(any(DormRoom.class));
    }
}
