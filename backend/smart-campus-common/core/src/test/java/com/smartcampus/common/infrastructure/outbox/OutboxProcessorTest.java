package com.smartcampus.common.infrastructure.outbox;
import com.smartcampus.common.test.BaseUnitTest;

import com.smartcampus.common.core.config.OutboxProperties;
import com.smartcampus.common.model.entity.base.OutboxEvent;
import com.smartcampus.common.persistence.service.OutboxEventService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

class OutboxProcessorTest extends BaseUnitTest {

    @Test
    void relayShouldMarkSuccessWhenDispatchOk() {
        OutboxEventService service = Mockito.mock(OutboxEventService.class);
        OutboxEventDispatcher dispatcher = Mockito.mock(OutboxEventDispatcher.class);
        OutboxProperties properties = new OutboxProperties();
        OutboxProcessor processor = new OutboxProcessor(service, dispatcher, properties);

        OutboxEvent event = new OutboxEvent();
        event.setId(1L);
        event.setEventType("CONSUME");
        event.setAggregateType("CARD_TRANSACTION");
        event.setRetryCount(0);
        event.setUpdatedAt(LocalDateTime.now());

        when(service.fetchPending(anyInt())).thenReturn(List.of(event));
        when(dispatcher.dispatch(event)).thenReturn(true);

        processor.relay();

        verify(dispatcher, times(1)).dispatch(event);
        verify(service, times(1)).markSuccess(event);
    }

    @Test
    void retryShouldMarkFailedWhenDispatchFails() {
        OutboxEventService service = Mockito.mock(OutboxEventService.class);
        OutboxEventDispatcher dispatcher = Mockito.mock(OutboxEventDispatcher.class);
        OutboxProperties properties = new OutboxProperties();
        properties.setRetryBackoffSeconds(30);
        OutboxProcessor processor = new OutboxProcessor(service, dispatcher, properties);

        OutboxEvent event = new OutboxEvent();
        event.setId(2L);
        event.setRetryCount(1);
        event.setUpdatedAt(LocalDateTime.now());

        when(service.fetchRetryable(anyInt())).thenReturn(List.of(event));
        when(dispatcher.dispatch(event)).thenThrow(new RuntimeException("fail"));

        processor.retryFailed();

        verify(service, times(1)).markFailed(eq(event), eq(properties.getMaxRetry()), eq(properties.getRetryBackoffSeconds()));
    }
}
