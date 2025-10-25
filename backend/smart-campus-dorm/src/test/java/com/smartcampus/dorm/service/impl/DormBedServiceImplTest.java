package com.smartcampus.dorm.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.dorm.dto.DormBedDTO;
import com.smartcampus.dorm.entity.DormBed;
import com.smartcampus.dorm.entity.DormBuilding;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.mapper.DormBedMapper;
import com.smartcampus.dorm.mapper.DormBuildingMapper;
import com.smartcampus.dorm.mapper.DormRoomMapper;
import com.smartcampus.dorm.vo.DormBedVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.beans.BeanUtils;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * 宿舍床位服务测试类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("宿舍床位服务测试")
class DormBedServiceImplTest {

    @Mock
    private DormBedMapper dormBedMapper;
    @Mock
    private DormRoomMapper roomMapper;
    @Mock
    private DormBuildingMapper buildingMapper;

    @InjectMocks
    private DormBedServiceImpl dormBedService;

    private DormBed testEntity;
    private DormBedDTO testDto;

    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(dormBedService, "baseMapper", dormBedMapper);
        // 艹，这个SB的MyBatis-Plus需要手动设置baseMapper
        org.springframework.test.util.ReflectionTestUtils.setField(dormBedService, "baseMapper", dormBedMapper);

        testEntity = new DormBed();
        testEntity.setId(1L);
        testEntity.setRoomId(1L);
        testEntity.setBuildingId(1L);
        testEntity.setBedNumber("A1");
        testEntity.setBedStatus(1); // 1-可用

        testDto = new DormBedDTO();
        BeanUtils.copyProperties(testEntity, testDto);
    }

    @Test
    @DisplayName("创建床位 - 成功")
    void testAdd_Success() {
        when(roomMapper.selectById(anyLong())).thenReturn(new DormRoom());
        when(dormBedMapper.selectOne(any())).thenReturn(null);
        when(dormBedMapper.insert(any(DormBed.class))).thenAnswer(invocation -> {
            DormBed bed = invocation.getArgument(0);
            bed.setId(1L);
            return 1;
        });

        Long id = dormBedService.add(testDto);

        assertNotNull(id);
        assertEquals(1L, id);
        verify(dormBedMapper, times(1)).insert(any(DormBed.class));
    }

    @Test
    @DisplayName("创建床位 - 床位号重复")
    void testAdd_DuplicateBedNumber() {
        when(roomMapper.selectById(anyLong())).thenReturn(new DormRoom());
        when(dormBedMapper.selectOne(any())).thenReturn(new DormBed());

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            dormBedService.add(testDto);
        });

        assertEquals("该房间床位号已存在", exception.getMessage());
        verify(dormBedMapper, never()).insert(any(DormBed.class));
    }

    @Test
    @DisplayName("查询房间可用床位 - 成功")
    void testGetAvailableBeds_Success() {
        List<DormBed> mockList = Collections.singletonList(testEntity);
        DormRoom mockRoom = new DormRoom();
        mockRoom.setRoomNumber("101");
        mockRoom.setBuildingId(1L);
        DormBuilding mockBuilding = new DormBuilding();
        mockBuilding.setBuildingName("Building A");

        when(dormBedMapper.selectList(any())).thenReturn(mockList);
        when(roomMapper.selectById(1L)).thenReturn(mockRoom);
        when(buildingMapper.selectById(1L)).thenReturn(mockBuilding);

        List<DormBedVO> beds = dormBedService.getAvailableBeds(1L);

        assertNotNull(beds);
        assertEquals(1, beds.size());
        assertEquals("A1", beds.get(0).getBedNumber());
        assertEquals("101", beds.get(0).getRoomNumber());
        assertEquals("Building A", beds.get(0).getBuildingName());
        verify(dormBedMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("更新床位信息 - 成功")
    void testUpdate_Success() {
        when(dormBedMapper.selectById(1L)).thenReturn(testEntity);
        when(dormBedMapper.updateById(any(DormBed.class))).thenReturn(1);

        DormBedDTO updateDto = new DormBedDTO();
        updateDto.setId(1L);
        updateDto.setBedStatus(2); // 2-占用
        dormBedService.update(updateDto);

        verify(dormBedMapper, times(1)).updateById(any(DormBed.class));
    }
}
