package com.smartcampus.common.core.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.Collections;
import java.util.List;

/**
 * Redis布隆过滤器管理器
 * 
 * 基于Redis位图实现的分布式布隆过滤器
 * 使用多个哈希函数降低误判率
 * 
 * @author BaSui
 * @date 2025-10-25
 */
@Slf4j
@RequiredArgsConstructor
public class RedisBloomFilterManager {

    private final StringRedisTemplate redisTemplate;

    /**
     * 布隆过滤器位图大小（1000万位 ≈ 1.2MB）
     */
    private static final long BIT_SIZE = 10000000L;

    /**
     * 哈希函数数量（越多误判率越低，但查询越慢）
     */
    private static final int HASH_FUNCTIONS = 7;

    /**
     * 添加元素到布隆过滤器
     * 
     * @param key 过滤器key
     * @param value 要添加的值
     */
    public void add(String key, String value) {
        List<Long> offsets = getHashOffsets(value);
        
        for (Long offset : offsets) {
            redisTemplate.opsForValue().setBit(key, offset, true);
        }
        
        log.debug("添加元素到布隆过滤器: key={}, value={}", key, value);
    }

    /**
     * 批量添加元素
     * 
     * @param key 过滤器key
     * @param values 要添加的值列表
     */
    public void addAll(String key, List<String> values) {
        // 使用Lua脚本批量操作，提高性能
        String luaScript = 
            "for i, offset in ipairs(ARGV) do " +
            "    redis.call('SETBIT', KEYS[1], offset, 1) " +
            "end " +
            "return 1";
        
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(luaScript, Long.class);
        
        for (String value : values) {
            List<Long> offsets = getHashOffsets(value);
            String[] offsetsArray = offsets.stream()
                .map(String::valueOf)
                .toArray(String[]::new);
            
            redisTemplate.execute(script, Collections.singletonList(key), (Object[]) offsetsArray);
        }
        
        log.info("批量添加元素到布隆过滤器: key={}, count={}", key, values.size());
    }

    /**
     * 判断元素是否可能存在
     * 
     * @param key 过滤器key
     * @param value 要判断的值
     * @return true-可能存在, false-一定不存在
     */
    public boolean mightContain(String key, String value) {
        List<Long> offsets = getHashOffsets(value);
        
        for (Long offset : offsets) {
            Boolean bit = redisTemplate.opsForValue().getBit(key, offset);
            if (bit == null || !bit) {
                // 只要有一个位为0，说明元素一定不存在
                return false;
            }
        }
        
        // 所有位都为1，元素可能存在（也可能误判）
        return true;
    }

    /**
     * 清空布隆过滤器
     * 
     * @param key 过滤器key
     */
    public void clear(String key) {
        redisTemplate.delete(key);
        log.info("清空布隆过滤器: key={}", key);
    }

    /**
     * 计算多个哈希偏移量
     * 
     * 使用双重哈希技巧: h(i) = hash1 + i * hash2
     * 
     * @param value 输入值
     * @return 哈希偏移量列表
     */
    private List<Long> getHashOffsets(String value) {
        long hash1 = hash1(value);
        long hash2 = hash2(value);
        
        List<Long> offsets = new java.util.ArrayList<>();
        for (int i = 0; i < HASH_FUNCTIONS; i++) {
            long offset = Math.abs((hash1 + i * hash2) % BIT_SIZE);
            offsets.add(offset);
        }
        
        return offsets;
    }

    /**
     * 第一个哈希函数 (MurmurHash)
     */
    private long hash1(String value) {
        return Math.abs(com.google.common.hash.Hashing.murmur3_128()
            .hashString(value, java.nio.charset.StandardCharsets.UTF_8)
            .asLong());
    }

    /**
     * 第二个哈希函数 (SipHash)
     */
    private long hash2(String value) {
        return Math.abs(com.google.common.hash.Hashing.sipHash24()
            .hashString(value, java.nio.charset.StandardCharsets.UTF_8)
            .asLong());
    }

    /**
     * 估算布隆过滤器的误判率
     * 
     * FPP ≈ (1 - e^(-k*n/m))^k
     * k: 哈希函数数量
     * n: 已添加元素数量
     * m: 位图大小
     * 
     * @param addedCount 已添加元素数量
     * @return 误判率
     */
    public double estimateFalsePositiveRate(long addedCount) {
        double k = HASH_FUNCTIONS;
        double n = addedCount;
        double m = BIT_SIZE;
        
        return Math.pow(1 - Math.exp(-k * n / m), k);
    }
}
