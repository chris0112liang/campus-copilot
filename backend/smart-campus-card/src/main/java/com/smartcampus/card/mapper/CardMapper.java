package com.smartcampus.card.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.vo.CardStatisticsVO;
import com.smartcampus.card.vo.CardVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 一卡通Mapper接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 一卡通数据访问层接口
 */
@Mapper
public interface CardMapper extends BaseMapper<Card> {

    /**
     * 分页查询（关联用户信息）
     */
    Page<CardVO> selectCardPage(Page<CardVO> page, @Param("queryDTO") Object queryDTO);

    /**
     * 根据ID查询详情（关联用户信息）
     */
    CardVO selectCardById(@Param("id") Long id);

    /**
     * 兼容H2：覆盖BaseMapper默认selectById，避免方言/拦截器差异导致查询不到
     */
    @Override
    @Select("SELECT * FROM campus_card WHERE id = #{id}")
    Card selectById(java.io.Serializable id);

    /**
     * 根据卡号查询
     */
    @Select("SELECT * FROM campus_card WHERE card_number = #{cardNumber} AND deleted = 0")
    Card selectByCardNumber(@Param("cardNumber") String cardNumber);

    /**
     * 根据用户ID查询
     */
    @Select("SELECT * FROM campus_card WHERE user_id = #{userId} AND status = 'NORMAL' AND deleted = 0")
    Card selectByUserId(@Param("userId") Long userId);

    /**
     * 更新余额（带乐观锁）
     */
    @Update("UPDATE campus_card SET balance = balance + #{amount}, version = version + 1, " +
            "update_time = CURRENT_TIMESTAMP WHERE id = #{id} AND version = #{version}")
    int updateBalance(@Param("id") Long id, @Param("amount") BigDecimal amount,
                     @Param("version") Integer version);

    /**
     * 更新状态
     */
    @Update("UPDATE campus_card SET status = #{status}, update_time = CURRENT_TIMESTAMP WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 统计信息
     */
    @Select("SELECT " +
            "COUNT(*) AS totalCards, " +
            "COUNT(CASE WHEN status = 'NORMAL' THEN 1 END) AS normalCards, " +
            "COUNT(CASE WHEN status = 'LOST' THEN 1 END) AS lostCards, " +
            "COUNT(CASE WHEN status = 'FROZEN' THEN 1 END) AS frozenCards, " +
            "SUM(balance) AS totalBalance, " +
            "AVG(balance) AS avgBalance " +
            "FROM campus_card WHERE deleted = 0")
    CardStatisticsVO selectStatistics();

    /**
     * 扣款消费（原子更新余额）
     */
    @Update("UPDATE campus_card SET balance = balance - #{amount}, update_time = #{updateTime}, last_use_time = #{lastUseTime} " +
            "WHERE id = #{cardId} AND status = 'NORMAL' AND deleted = 0 AND balance >= #{amount}")
    int consumeBalance(@Param("cardId") Long cardId,
                       @Param("amount") BigDecimal amount,
                       @Param("updateTime") LocalDateTime updateTime,
                       @Param("lastUseTime") LocalDateTime lastUseTime);

    /**
     * 批量查询卡号
     */
    @Select("<script>" +
            "SELECT * FROM campus_card WHERE card_number IN " +
            "<foreach collection='cardNumbers' item='cardNumber' open='(' separator=',' close=')'>" +
            "#{cardNumber}" +
            "</foreach>" +
            " AND deleted = 0" +
            "</script>")
    List<Card> selectByCardNumbers(@Param("cardNumbers") List<String> cardNumbers);

    /**
     * 生成新卡号（获取最大卡号）
     */
    @Select("SELECT MAX(card_number) FROM campus_card")
    String selectMaxCardNumber();

    /**
     * 查询即将过期的卡片
     */
    @Select("SELECT * FROM campus_card WHERE valid_until <= DATEADD('DAY', 30, CURRENT_TIMESTAMP) " +
            "AND status = 'NORMAL' AND deleted = 0")
    List<Card> selectExpiringCards();
}
