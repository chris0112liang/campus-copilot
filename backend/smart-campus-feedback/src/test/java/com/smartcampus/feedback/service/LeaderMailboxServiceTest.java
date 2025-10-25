package com.smartcampus.feedback.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.feedback.FeedbackTestApplication;
import com.smartcampus.feedback.dto.LeaderMailboxSubmitDTO;
import com.smartcampus.feedback.entity.LeaderMailbox;
import com.smartcampus.feedback.vo.LeaderMailboxVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 领导信箱Service测试类（TDD红阶段）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 完整测试领导信箱的所有功能，覆盖率目标85%
 */
@SpringBootTest(classes = FeedbackTestApplication.class)
@Transactional
@Sql(scripts = "classpath:sql/schema-h2.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@DisplayName("领导信箱Service测试")
public class LeaderMailboxServiceTest {

    @Autowired
    private LeaderMailboxService leaderMailboxService;

    // ==================== 提交功能测试 ====================

    @Test
    @DisplayName("1. 提交成功 - 基本功能")
    public void testSubmit_Success() {
        // Given: 准备提交数据
        LeaderMailboxSubmitDTO dto = new LeaderMailboxSubmitDTO();
        dto.setTitle("测试标题");
        dto.setContent("测试内容");
        dto.setIsAnonymous(false);
        dto.setSubmitterName("张三");
        dto.setSubmitterContact("test@example.com");

        // When: 提交
        String queryCode = leaderMailboxService.submit(dto, "127.0.0.1");

        // Then: 验证查询码
        assertNotNull(queryCode, "查询码不能为空");
        assertEquals(16, queryCode.length(), "查询码长度应为16位");
        assertTrue(queryCode.matches("[A-Z0-9]{16}"), "查询码应为16位大写字母或数字");
    }

    @Test
    @DisplayName("2. 提交成功 - 匿名模式")
    public void testSubmit_Anonymous() {
        // Given: 准备匿名提交数据
        LeaderMailboxSubmitDTO dto = new LeaderMailboxSubmitDTO();
        dto.setTitle("匿名测试");
        dto.setContent("匿名内容");
        dto.setIsAnonymous(true);

        // When: 匿名提交
        String queryCode = leaderMailboxService.submit(dto, "127.0.0.1");

        // Then: 验证匿名提交
        assertNotNull(queryCode);
        LeaderMailboxVO vo = leaderMailboxService.queryByCode(queryCode);
        assertTrue(vo.getIsAnonymous(), "应该标记为匿名");
        // 注意：匿名时联系方式可能为空或脱敏，根据实际实现调整断言
    }

    @Test
    @DisplayName("3. 提交成功 - 带分类")
    public void testSubmit_WithCategory() {
        // Given: 准备带分类的数据
        LeaderMailboxSubmitDTO dto = new LeaderMailboxSubmitDTO();
        dto.setTitle("分类测试");
        dto.setContent("分类内容");
        dto.setCategory("教学管理");
        dto.setIsAnonymous(false);

        // When: 提交
        String queryCode = leaderMailboxService.submit(dto, "127.0.0.1");

        // Then: 验证分类
        LeaderMailboxVO vo = leaderMailboxService.queryByCode(queryCode);
        assertEquals("教学管理", vo.getCategory(), "分类应匹配");
    }

    // ==================== 查询功能测试 ====================

    @Test
    @DisplayName("4. 查询成功 - 通过查询码")
    public void testQueryByCode_Success() {
        // Given: 先提交一条记录
        LeaderMailboxSubmitDTO dto = new LeaderMailboxSubmitDTO();
        dto.setTitle("查询测试");
        dto.setContent("查询内容");
        dto.setIsAnonymous(false);
        String queryCode = leaderMailboxService.submit(dto, "127.0.0.1");

        // When: 查询
        LeaderMailboxVO vo = leaderMailboxService.queryByCode(queryCode);

        // Then: 验证查询结果
        assertNotNull(vo, "查询结果不应为空");
        assertEquals("查询测试", vo.getTitle(), "标题应匹配");
        assertEquals("待处理", vo.getStatus(), "初始状态应为待处理");
    }

    @Test
    @DisplayName("5. 查询失败 - 无效查询码")
    public void testQueryByCode_NotFound() {
        // Given: 无效查询码
        String invalidCode = "INVALID_CODE_1234";

        // When & Then: 查询应抛出异常
        assertThrows(Exception.class, () -> {
            leaderMailboxService.queryByCode(invalidCode);
        }, "无效查询码应抛出异常");
    }

    // ==================== 分页查询测试 ====================

    @Test
    @DisplayName("6. 分页查询 - 全部记录")
    public void testPage_AllRecords() {
        // Given: 准备分页参数
        Page<LeaderMailbox> page = new Page<>(1, 10);

        // When: 分页查询全部记录
        Page<LeaderMailboxVO> result = leaderMailboxService.page(page, null, null);

        // Then: 验证分页结果
        assertNotNull(result, "分页结果不应为空");
        assertTrue(result.getTotal() >= 0, "总数应大于等于0");
    }

    @Test
    @DisplayName("7. 分页查询 - 按状态筛选")
    public void testPage_FilterByStatus() {
        // Given: 先提交一条"待处理"记录
        LeaderMailboxSubmitDTO dto = new LeaderMailboxSubmitDTO();
        dto.setTitle("状态筛选测试");
        dto.setContent("测试内容");
        dto.setIsAnonymous(false);
        leaderMailboxService.submit(dto, "127.0.0.1");

        // When: 查询"待处理"状态的记录
        Page<LeaderMailbox> page = new Page<>(1, 10);
        Page<LeaderMailboxVO> result = leaderMailboxService.page(page, "待处理", null);

        // Then: 验证所有记录都是"待处理"状态
        assertNotNull(result);
        result.getRecords().forEach(vo -> 
            assertEquals("待处理", vo.getStatus(), "所有记录应为待处理状态")
        );
    }

    @Test
    @DisplayName("8. 分页查询 - 按分类筛选")
    public void testPage_FilterByCategory() {
        // Given: 先提交一条"教学管理"分类记录
        LeaderMailboxSubmitDTO dto = new LeaderMailboxSubmitDTO();
        dto.setTitle("分类筛选测试");
        dto.setContent("测试内容");
        dto.setCategory("教学管理");
        dto.setIsAnonymous(false);
        leaderMailboxService.submit(dto, "127.0.0.1");

        // When: 查询"教学管理"分类的记录
        Page<LeaderMailbox> page = new Page<>(1, 10);
        Page<LeaderMailboxVO> result = leaderMailboxService.page(page, null, "教学管理");

        // Then: 验证所有记录都是"教学管理"分类
        assertNotNull(result);
        result.getRecords().forEach(vo -> 
            assertEquals("教学管理", vo.getCategory(), "所有记录应为教学管理分类")
        );
    }

    // ==================== 分配功能测试 ====================

    @Test
    @DisplayName("9. 分配处理人 - 状态变更为处理中")
    public void testAssign_Success() {
        // Given: 先提交一条记录
        LeaderMailboxSubmitDTO dto = new LeaderMailboxSubmitDTO();
        dto.setTitle("分配测试");
        dto.setContent("分配内容");
        dto.setIsAnonymous(false);
        dto.setSubmitterName("李四");
        String queryCode = leaderMailboxService.submit(dto, "127.0.0.1");
        LeaderMailboxVO vo = leaderMailboxService.queryByCode(queryCode);

        // When: 分配处理人
        Long deptId = 1L;
        Long userId = 10L;
        leaderMailboxService.assign(vo.getId(), deptId, userId);

        // Then: 验证状态变更
        LeaderMailboxVO updated = leaderMailboxService.queryByCode(queryCode);
        assertEquals("处理中", updated.getStatus(), "状态应变更为处理中");
    }

    // ==================== 回复功能测试 ====================

    @Test
    @DisplayName("10. 回复信件 - 状态变更为已回复")
    public void testReply_Success() {
        // Given: 先提交并分配
        LeaderMailboxSubmitDTO dto = new LeaderMailboxSubmitDTO();
        dto.setTitle("回复测试");
        dto.setContent("回复内容");
        dto.setIsAnonymous(false);
        String queryCode = leaderMailboxService.submit(dto, "127.0.0.1");
        LeaderMailboxVO vo = leaderMailboxService.queryByCode(queryCode);
        leaderMailboxService.assign(vo.getId(), 1L, 10L);

        // When: 回复
        String replyContent = "感谢您的反馈，已处理完毕。";
        leaderMailboxService.reply(vo.getId(), replyContent, 10L);

        // Then: 验证状态变更和回复内容
        LeaderMailboxVO updated = leaderMailboxService.queryByCode(queryCode);
        assertEquals("已回复", updated.getStatus(), "状态应变更为已回复");
        assertEquals(replyContent, updated.getReplyContent(), "回复内容应匹配");
        assertNotNull(updated.getReplyAt(), "回复时间不应为空");
    }

    // ==================== 满意度评价测试 ====================

    @Test
    @DisplayName("11. 满意度评价 - 5分满意")
    public void testRate_Success() {
        // Given: 先提交、分配、回复
        LeaderMailboxSubmitDTO dto = new LeaderMailboxSubmitDTO();
        dto.setTitle("评价测试");
        dto.setContent("评价内容");
        dto.setIsAnonymous(false);
        String queryCode = leaderMailboxService.submit(dto, "127.0.0.1");
        LeaderMailboxVO vo = leaderMailboxService.queryByCode(queryCode);
        leaderMailboxService.assign(vo.getId(), 1L, 10L);
        leaderMailboxService.reply(vo.getId(), "已处理", 10L);

        // When: 评价（只有评分，没有评价内容参数）
        leaderMailboxService.rate(queryCode, 5);

        // Then: 验证评价
        LeaderMailboxVO updated = leaderMailboxService.queryByCode(queryCode);
        assertEquals(5, updated.getSatisfactionScore(), "评分应为5分");
    }

    // ==================== 关闭功能测试 ====================

    @Test
    @DisplayName("12. 关闭信件 - 状态变更为已关闭")
    public void testClose_Success() {
        // Given: 先提交一条记录
        LeaderMailboxSubmitDTO dto = new LeaderMailboxSubmitDTO();
        dto.setTitle("关闭测试");
        dto.setContent("关闭内容");
        dto.setIsAnonymous(false);
        String queryCode = leaderMailboxService.submit(dto, "127.0.0.1");
        LeaderMailboxVO vo = leaderMailboxService.queryByCode(queryCode);

        // When: 关闭
        leaderMailboxService.close(vo.getId(), 10L);

        // Then: 验证状态变更
        LeaderMailboxVO updated = leaderMailboxService.queryByCode(queryCode);
        assertEquals("已关闭", updated.getStatus(), "状态应变更为已关闭");
    }

    // ==================== 统计功能测试 ====================

    @Test
    @DisplayName("13. 统计功能 - 按状态和分类统计")
    public void testCount_Success() {
        // Given: 提交多条不同状态和分类的记录
        LeaderMailboxSubmitDTO dto1 = new LeaderMailboxSubmitDTO();
        dto1.setTitle("统计测试1");
        dto1.setContent("内容1");
        dto1.setCategory("教学管理");
        dto1.setIsAnonymous(false);
        leaderMailboxService.submit(dto1, "127.0.0.1");

        LeaderMailboxSubmitDTO dto2 = new LeaderMailboxSubmitDTO();
        dto2.setTitle("统计测试2");
        dto2.setContent("内容2");
        dto2.setCategory("学生工作");
        dto2.setIsAnonymous(false);
        leaderMailboxService.submit(dto2, "127.0.0.1");

        // When: 统计"待处理"状态的数量
        Long pendingCount = leaderMailboxService.countByStatus("待处理");

        // Then: 验证统计结果
        assertTrue(pendingCount >= 2, "待处理的记录应至少有2条");
    }
}
