package com.smartcampus.card.event;

import com.smartcampus.card.entity.CardTransaction;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 交易创建事件
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 当新交易创建时发布此事件，用于触发实时异常检测
 */
@Getter
public class TransactionCreatedEvent extends ApplicationEvent {

    /**
     * 交易记录
     */
    private final CardTransaction transaction;

    /**
     * 事件发布时间戳
     */
    private final long publishTimestamp;

    public TransactionCreatedEvent(Object source, CardTransaction transaction) {
        super(source);
        this.transaction = transaction;
        this.publishTimestamp = System.currentTimeMillis();
    }
}
