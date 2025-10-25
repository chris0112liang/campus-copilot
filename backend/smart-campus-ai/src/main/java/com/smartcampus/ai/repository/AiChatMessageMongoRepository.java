package com.smartcampus.ai.repository;

import com.smartcampus.ai.document.AiChatMessageDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI聊天消息MongoDB Repository
 *
 * <p>BaSui我用Spring Data MongoDB,这个SB框架写Repository真tm简单!
 * 方法命名遵循规范,自动生成查询,省得BaSui写一堆查询语句!
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Repository
public interface AiChatMessageMongoRepository extends MongoRepository<AiChatMessageDocument, String> {

    /**
     * 根据会话ID查询消息列表
     *
     * @param sessionId 会话ID
     * @return 消息列表
     */
    List<AiChatMessageDocument> findBySessionIdAndDeletedFalseOrderByCreatedAtAsc(Long sessionId);

    /**
     * 根据用户ID查询最近N条消息
     *
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 消息分页
     */
    Page<AiChatMessageDocument> findByUserIdAndDeletedFalseOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * 根据AI模型查询消息统计
     *
     * @param modelName 模型名称
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 消息列表
     */
    List<AiChatMessageDocument> findByModelNameAndCreatedAtBetweenAndDeletedFalse(
            String modelName,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    /**
     * 全文搜索消息内容 (BaSui我用MongoDB的文本搜索功能)
     *
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 消息分页
     */
    @Query("{ 'content': { $regex: ?0, $options: 'i' }, 'deleted': false }")
    Page<AiChatMessageDocument> searchByContent(String keyword, Pageable pageable);

    /**
     * 统计用户消息总数
     *
     * @param userId 用户ID
     * @return 消息总数
     */
    long countByUserIdAndDeletedFalse(Long userId);

    /**
     * 统计模型Token消耗
     *
     * @param modelName 模型名称
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return Token消耗总和 (需要自定义实现)
     */
    @Query(value = "{ 'modelName': ?0, 'createdAt': { $gte: ?1, $lte: ?2 }, 'deleted': false }",
           count = true)
    long countTokensByModel(String modelName, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 删除指定时间之前的消息 (物理删除,释放MongoDB空间)
     *
     * @param beforeTime 时间点
     */
    void deleteByCreatedAtBefore(LocalDateTime beforeTime);

    /**
     * 软删除会话的所有消息
     *
     * @param sessionId 会话ID
     * @return 更新条数 (需要自定义实现)
     */
    @Query(value = "{ 'sessionId': ?0 }", delete = true)
    void softDeleteBySessionId(Long sessionId);
}
