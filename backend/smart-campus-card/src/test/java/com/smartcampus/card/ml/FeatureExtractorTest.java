package com.smartcampus.card.ml;
import com.smartcampus.card.BaseTest;

import com.smartcampus.card.entity.CardTransaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * 特征提取器测试类 - B3任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 测试交易特征提取：频率、金额方差、时间模式、滑动窗口性能（T+0实时）
 */
@DisplayName("B3: 统计特征提取器测试")
class FeatureExtractorTest extends BaseTest {

    private FeatureExtractor featureExtractor;
    private List<CardTransaction> transactions;

    @BeforeEach
    public void setUp() {
        super.setUp();
        featureExtractor = new FeatureExtractor();
        transactions = createMockTransactions();
    }

    @Test
    @DisplayName("测试1: 交易频率特征提取")
    void should_ExtractFrequency_When_CalculatingTransactionRate() {
        // Given - 10笔交易在1小时内

        // When - 提取频率特征
        TransactionFeatures features = featureExtractor.extractFeatures(
                1L, // cardId
                transactions,
                LocalDateTime.now().minusHours(1),
                LocalDateTime.now()
        );

        // Then - 验证频率计算
        assertThat(features.getTransactionFrequency()).isEqualTo(10.0); // 10笔/小时
        assertThat(features.getTransactionCount()).isEqualTo(10);
    }

    @Test
    @DisplayName("测试2: 金额统计特征（均值、方差、标准差）")
    void should_ExtractAmountStatistics_When_AnalyzingTransactions() {
        // Given - 金额：50, 60, 70, 80, 90, 100, 110, 120, 130, 140
        
        // When
        TransactionFeatures features = featureExtractor.extractFeatures(
                1L, transactions, 
                LocalDateTime.now().minusHours(1), 
                LocalDateTime.now()
        );

        // Then - 验证统计特征
        assertThat(features.getAvgAmount()).isEqualTo(95.0); // 平均值
        assertThat(features.getMinAmount()).isEqualTo(50.0);
        assertThat(features.getMaxAmount()).isEqualTo(140.0);
        assertThat(features.getAmountStdDev()).isGreaterThan(0); // 标准差>0
        assertThat(features.getAmountVariance()).isGreaterThan(0); // 方差>0
    }

    @Test
    @DisplayName("测试3: 时间模式特征提取")
    void should_ExtractTimePatterns_When_AnalyzingBehavior() {
        // Given - 不同时间段的交易

        // When
        TransactionFeatures features = featureExtractor.extractFeatures(
                1L, transactions, 
                LocalDateTime.now().minusDays(1), 
                LocalDateTime.now()
        );

        // Then - 验证时间模式
        Map<String, Integer> hourDistribution = features.getHourDistribution();
        assertThat(hourDistribution).isNotEmpty();
        
        // 验证是否有深夜交易（23:00-6:00）
        Boolean hasMidnightTransaction = features.getHasMidnightTransaction();
        assertThat(hasMidnightTransaction).isNotNull();
    }

    @Test
    @DisplayName("测试4: 滑动窗口特征计算（T+0实时）")
    void should_CalculateSlidingWindow_When_RealtimeProcessing() {
        // Given - 滑动窗口大小：30分钟
        int windowMinutes = 30;

        // When - 实时计算特征
        long startTime = System.currentTimeMillis();
        
        TransactionFeatures features = featureExtractor.extractFeaturesWithSlidingWindow(
                1L,
                transactions,
                windowMinutes
        );
        
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        // Then - 验证实时性（应该很快完成）
        assertThat(executionTime).isLessThan(100); // 小于100ms
        assertThat(features).isNotNull();
        assertThat(features.getWindowSize()).isEqualTo(windowMinutes);
    }

    @Test
    @DisplayName("测试5: 特征缓存机制")
    void should_CacheFeatures_When_SameCardQueried() {
        // Given
        Long cardId = 1L;

        // When - 第一次计算
        long firstTime = System.currentTimeMillis();
        TransactionFeatures features1 = featureExtractor.extractFeatures(
                cardId, transactions, 
                LocalDateTime.now().minusHours(1), 
                LocalDateTime.now()
        );
        long firstDuration = System.currentTimeMillis() - firstTime;

        // When - 第二次计算（应该从缓存获取）
        long secondTime = System.currentTimeMillis();
        TransactionFeatures features2 = featureExtractor.extractFeatures(
                cardId, transactions, 
                LocalDateTime.now().minusHours(1), 
                LocalDateTime.now()
        );
        long secondDuration = System.currentTimeMillis() - secondTime;

        // Then - 第二次应该更快（从缓存获取）
        assertThat(secondDuration).isLessThan(firstDuration);
        assertThat(features2.getAvgAmount()).isEqualTo(features1.getAvgAmount());
    }

    @Test
    @DisplayName("测试6: 特征归一化")
    void should_NormalizeFeatures_When_PreparingForML() {
        // Given
        TransactionFeatures features = featureExtractor.extractFeatures(
                1L, transactions, 
                LocalDateTime.now().minusHours(1), 
                LocalDateTime.now()
        );

        // When - 归一化处理
        Map<String, Double> normalizedFeatures = featureExtractor.normalize(features);

        // Then - 验证归一化值在[0,1]范围内
        normalizedFeatures.values().forEach(value -> {
            assertThat(value).isBetween(0.0, 1.0);
        });
    }

    @Test
    @DisplayName("测试7: 特征向量生成")
    void should_GenerateFeatureVector_When_PreparingForModel() {
        // Given
        TransactionFeatures features = featureExtractor.extractFeatures(
                1L, transactions, 
                LocalDateTime.now().minusHours(1), 
                LocalDateTime.now()
        );

        // When - 生成特征向量
        double[] featureVector = featureExtractor.toFeatureVector(features);

        // Then - 验证向量维度和值
        assertThat(featureVector).isNotNull();
        assertThat(featureVector.length).isGreaterThan(0);
        
        // 验证没有NaN或无穷值
        for (double value : featureVector) {
            assertThat(Double.isNaN(value)).isFalse();
            assertThat(Double.isInfinite(value)).isFalse();
        }
    }

    @Test
    @DisplayName("测试8: 空数据处理")
    void should_HandleEmptyData_When_NoTransactions() {
        // Given - 空交易列表
        List<CardTransaction> emptyList = new ArrayList<>();

        // When
        TransactionFeatures features = featureExtractor.extractFeatures(
                1L, emptyList, 
                LocalDateTime.now().minusHours(1), 
                LocalDateTime.now()
        );

        // Then - 应该返回默认特征值
        assertThat(features.getTransactionCount()).isEqualTo(0);
        assertThat(features.getAvgAmount()).isEqualTo(0.0);
    }

    @Test
    @DisplayName("测试9: 异常值检测")
    void should_DetectOutliers_When_UnusualPatterns() {
        // Given - 添加一笔异常大额交易
        CardTransaction outlier = new CardTransaction();
        outlier.setId(999L);
        outlier.setCardId(1L);
        outlier.setAmount(new BigDecimal("10000.00")); // 异常大额
        outlier.setTransactionTime(LocalDateTime.now());
        transactions.add(outlier);

        // When
        TransactionFeatures features = featureExtractor.extractFeatures(
                1L, transactions, 
                LocalDateTime.now().minusHours(1), 
                LocalDateTime.now()
        );

        // Then - 应该检测到异常值
        assertThat(features.getHasOutliers()).isTrue();
        assertThat(features.getMaxAmount()).isGreaterThan(1000.0);
    }

    @Test
    @DisplayName("测试10: 多维特征组合")
    void should_ExtractMultipleDimensions_When_ComprehensiveAnalysis() {
        // When
        TransactionFeatures features = featureExtractor.extractFeatures(
                1L, transactions, 
                LocalDateTime.now().minusDays(1), 
                LocalDateTime.now()
        );

        // Then - 验证多维特征都被提取
        assertThat(features.getTransactionFrequency()).isNotNull(); // 频率维度
        assertThat(features.getAvgAmount()).isNotNull(); // 金额维度
        assertThat(features.getHourDistribution()).isNotNull(); // 时间维度
        assertThat(features.getAmountVariance()).isNotNull(); // 统计维度
    }

    /**
     * 创建模拟交易数据
     */
    private List<CardTransaction> createMockTransactions() {
        List<CardTransaction> list = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 0; i < 10; i++) {
            CardTransaction tx = new CardTransaction();
            tx.setId((long) i);
            tx.setCardId(1L);
            tx.setAmount(new BigDecimal(50 + i * 10)); // 50, 60, 70, ... 140
            tx.setTransactionTime(now.minusMinutes(i * 5)); // 每5分钟一笔
            tx.setStatus("SUCCESS");
            list.add(tx);
        }

        return list;
    }
}
