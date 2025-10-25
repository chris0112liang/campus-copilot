package com.smartcampus.club.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.Club;
import com.smartcampus.club.enums.ClubStatus;
import com.smartcampus.club.mapper.ClubMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

/**
 * 社团服务测试类 - TDD测试驱动开发
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团注册管理测试用例（先写测试，再写实现）
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("社团服务测试 - TDD")
class ClubServiceImplTest  {

    @Mock
    private ClubMapper clubMapper;

    @InjectMocks
    private ClubServiceImpl clubService;

    private Club club;

    @BeforeEach
    public void setUp() {
        club = new Club();
        club.setId(1L);
        club.setClubName("计算机协会");
        club.setClubCode("CS2025001");
        club.setClubLevel(1); // 校级
        club.setClubType(1);  // 学术
        club.setDescription("专注于计算机技术学习与交流");
        club.setLogoUrl("http://example.com/logo.png");
        club.setAdvisorId(1001L);
        club.setAdvisorName("张教授");
        club.setPresidentId(2001L);
        club.setPresidentName("李明");
        club.setMemberCount(0);
        club.setStatus(ClubStatus.PENDING_APPROVAL.getCode());
        club.setEstablishDate(LocalDateTime.now());
    }

    @Test
    @DisplayName("创建社团申请 - 成功")
    void createClub_Success() {
        // Given
        given(clubMapper.selectByClubCode(club.getClubCode())).willReturn(null);
        given(clubMapper.insert(any(Club.class))).willReturn(1);

        // When
        boolean result = clubService.createClub(club);

        // Then
        assertThat(result).isTrue();
        assertThat(club.getStatus()).isEqualTo(ClubStatus.PENDING_APPROVAL.getCode());
        verify(clubMapper).insert(club);
    }

    @Test
    @DisplayName("创建社团申请 - 社团名称为空")
    void createClub_EmptyName() {
        // Given
        club.setClubName(null);

        // When & Then
        assertThatThrownBy(() -> clubService.createClub(club))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("社团名称不能为空");
    }

    @Test
    @DisplayName("创建社团申请 - 社团编号为空")
    void createClub_EmptyCode() {
        // Given
        club.setClubCode(null);

        // When & Then
        assertThatThrownBy(() -> clubService.createClub(club))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("社团编号不能为空");
    }

    @Test
    @DisplayName("创建社团申请 - 社团编号重复")
    void createClub_DuplicateCode() {
        // Given
        Club existingClub = new Club();
        existingClub.setClubCode(club.getClubCode());
        given(clubMapper.selectByClubCode(club.getClubCode())).willReturn(existingClub);

        // When & Then
        assertThatThrownBy(() -> clubService.createClub(club))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("社团编号已存在");
    }

    @Test
    @DisplayName("创建社团申请 - 社团级别无效")
    void createClub_InvalidLevel() {
        // Given
        club.setClubLevel(99); // 无效级别

        // When & Then
        assertThatThrownBy(() -> clubService.createClub(club))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("社团级别无效");
    }

    @Test
    @DisplayName("创建社团申请 - 社团类型无效")
    void createClub_InvalidType() {
        // Given
        club.setClubType(99); // 无效类型

        // When & Then
        assertThatThrownBy(() -> clubService.createClub(club))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("社团类型无效");
    }

    @Test
    @DisplayName("审批社团 - 通过")
    void approveClub_Approved() {
        // Given
        club.setStatus(ClubStatus.PENDING_APPROVAL.getCode());
        given(clubMapper.selectById(1L)).willReturn(club);
        given(clubMapper.updateById(any(Club.class))).willReturn(1);

        // When
        boolean result = clubService.approveClub(1L, true, null);

        // Then
        assertThat(result).isTrue();
        assertThat(club.getStatus()).isEqualTo(ClubStatus.ACTIVE.getCode());
        assertThat(club.getRejectReason()).isNull();
        verify(clubMapper).updateById(club);
    }

    @Test
    @DisplayName("审批社团 - 驳回")
    void approveClub_Rejected() {
        // Given
        club.setStatus(ClubStatus.PENDING_APPROVAL.getCode());
        given(clubMapper.selectById(1L)).willReturn(club);
        given(clubMapper.updateById(any(Club.class))).willReturn(1);

        // When
        boolean result = clubService.approveClub(1L, false, "社团简介不够详细");

        // Then
        assertThat(result).isTrue();
        assertThat(club.getStatus()).isEqualTo(ClubStatus.PENDING_APPROVAL.getCode());
        assertThat(club.getRejectReason()).isEqualTo("社团简介不够详细");
        verify(clubMapper).updateById(club);
    }

    @Test
    @DisplayName("审批社团 - 社团不存在")
    void approveClub_NotFound() {
        // Given
        given(clubMapper.selectById(1L)).willReturn(null);

        // When & Then
        assertThatThrownBy(() -> clubService.approveClub(1L, true, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("社团不存在");
    }

    @Test
    @DisplayName("审批社团 - 社团状态不是待审批")
    void approveClub_InvalidStatus() {
        // Given
        club.setStatus(ClubStatus.ACTIVE.getCode());
        given(clubMapper.selectById(1L)).willReturn(club);

        // When & Then
        assertThatThrownBy(() -> clubService.approveClub(1L, true, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("社团状态不是待审批，无法审批");
    }

    @Test
    @DisplayName("社团年审 - 成功")
    void annualReview_Success() {
        // Given
        club.setStatus(ClubStatus.ACTIVE.getCode());
        given(clubMapper.selectById(1L)).willReturn(club);
        given(clubMapper.updateById(any(Club.class))).willReturn(1);

        // When
        boolean result = clubService.annualReview(1L, true, null);

        // Then
        assertThat(result).isTrue();
        assertThat(club.getStatus()).isEqualTo(ClubStatus.ACTIVE.getCode());
        assertThat(club.getAnnualReviewDate()).isNotNull();
        verify(clubMapper).updateById(club);
    }

    @Test
    @DisplayName("社团年审 - 不通过")
    void annualReview_Failed() {
        // Given
        club.setStatus(ClubStatus.ACTIVE.getCode());
        given(clubMapper.selectById(1L)).willReturn(club);
        given(clubMapper.updateById(any(Club.class))).willReturn(1);

        // When
        boolean result = clubService.annualReview(1L, false, "活动次数不足");

        // Then
        assertThat(result).isTrue();
        assertThat(club.getStatus()).isEqualTo(ClubStatus.ANNUAL_REVIEW.getCode());
        assertThat(club.getRejectReason()).isEqualTo("活动次数不足");
        verify(clubMapper).updateById(club);
    }

    @Test
    @DisplayName("更新社团信息 - 成功")
    void updateClub_Success() {
        // Given
        given(clubMapper.selectById(1L)).willReturn(club);
        given(clubMapper.updateById(any(Club.class))).willReturn(1);

        Club updateData = new Club();
        updateData.setDescription("更新后的社团简介");
        updateData.setLogoUrl("http://example.com/new-logo.png");

        // When
        boolean result = clubService.updateClub(1L, updateData);

        // Then
        assertThat(result).isTrue();
        assertThat(club.getDescription()).isEqualTo("更新后的社团简介");
        assertThat(club.getLogoUrl()).isEqualTo("http://example.com/new-logo.png");
        verify(clubMapper).updateById(club);
    }

    @Test
    @DisplayName("注销社团 - 成功")
    void deactivateClub_Success() {
        // Given
        club.setStatus(ClubStatus.ACTIVE.getCode());
        given(clubMapper.selectById(1L)).willReturn(club);
        given(clubMapper.updateById(any(Club.class))).willReturn(1);

        // When
        boolean result = clubService.deactivateClub(1L, "社团自愿注销");

        // Then
        assertThat(result).isTrue();
        assertThat(club.getStatus()).isEqualTo(ClubStatus.DEACTIVATED.getCode());
        verify(clubMapper).updateById(club);
    }

    @Test
    @DisplayName("查询社团列表 - 分页")
    void listClubs_Paginated() {
        // Given
        Page<Club> page = new Page<>(1, 10);
        Page<Club> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(club));
        resultPage.setTotal(1);

        given(clubMapper.selectPage(any(), any())).willReturn(resultPage);

        // When
        Page<Club> result = clubService.listClubs(page, null, null, null);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @DisplayName("查询社团详情 - 存在")
    void getClubById_Found() {
        // Given
        given(clubMapper.selectById(1L)).willReturn(club);

        // When
        Club result = clubService.getClubById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getClubName()).isEqualTo("计算机协会");
    }

    @Test
    @DisplayName("查询社团详情 - 不存在")
    void getClubById_NotFound() {
        // Given
        given(clubMapper.selectById(1L)).willReturn(null);

        // When
        Club result = clubService.getClubById(1L);

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("按级别查询社团列表")
    void listClubsByLevel_Success() {
        // Given
        Page<Club> page = new Page<>(1, 10);
        Page<Club> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(club));
        resultPage.setTotal(1);

        given(clubMapper.selectPage(any(), any())).willReturn(resultPage);

        // When
        Page<Club> result = clubService.listClubs(page, 1, null, null);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getClubLevel()).isEqualTo(1);
    }

    @Test
    @DisplayName("按类型查询社团列表")
    void listClubsByType_Success() {
        // Given
        Page<Club> page = new Page<>(1, 10);
        Page<Club> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(club));
        resultPage.setTotal(1);

        given(clubMapper.selectPage(any(), any())).willReturn(resultPage);

        // When
        Page<Club> result = clubService.listClubs(page, null, 1, null);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getClubType()).isEqualTo(1);
    }

    @Test
    @DisplayName("按状态查询社团列表")
    void listClubsByStatus_Success() {
        // Given
        Page<Club> page = new Page<>(1, 10);
        Page<Club> resultPage = new Page<>(1, 10);
        resultPage.setRecords(Arrays.asList(club));
        resultPage.setTotal(1);

        given(clubMapper.selectPage(any(), any())).willReturn(resultPage);

        // When
        Page<Club> result = clubService.listClubs(page, null, null, ClubStatus.PENDING_APPROVAL.getCode());

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getRecords().get(0).getStatus()).isEqualTo(ClubStatus.PENDING_APPROVAL.getCode());
    }
}
