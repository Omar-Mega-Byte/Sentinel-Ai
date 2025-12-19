package com.sentinel.aiclassification.service;

import com.sentinel.aiclassification.dto.TicketDto;
import com.sentinel.aiclassification.event.TicketClassifiedEvent;
import com.sentinel.aiclassification.messaging.RabbitMQPublisher;
import com.sentinel.aiclassification.model.ClassificationLog;
import com.sentinel.aiclassification.model.TicketCategory;
import com.sentinel.aiclassification.repository.ClassificationLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ClassificationService.
 */
@ExtendWith(MockitoExtension.class)
class ClassificationServiceTest {

        @Mock
        private GroqApiService groqApiService;

        @Mock
        private TicketIngestionClient ticketIngestionClient;

        @Mock
        private ClassificationLogRepository classificationLogRepository;

        @Mock
        private RabbitMQPublisher rabbitMQPublisher;

        @InjectMocks
        private ClassificationService classificationService;

        @BeforeEach
        @SuppressWarnings("null") // JpaRepository.save() never returns null
        void setUp() {
                ReflectionTestUtils.setField(classificationService, "modelVersion", "llama3-8b-8192");
        }

        @Test
        @SuppressWarnings("null") // JpaRepository.save() never returns null
        void testProcessTicketClassification_Success() {
                // Given
                Long ticketId = 1L;
                TicketDto ticket = TicketDto.builder()
                                .id(ticketId)
                                .subject("Billing issue")
                                .description("I was charged twice")
                                .userEmail("test@example.com")
                                .build();

                Map<String, Object> classificationResult = Map.of(
                                "category", TicketCategory.BILLING,
                                "confidence", BigDecimal.valueOf(0.95),
                                "rawResponse", "{\"category\":\"BILLING\",\"confidence\":0.95}");

                when(ticketIngestionClient.getTicketById(ticketId)).thenReturn(ticket);
                when(groqApiService.classifyTicket(eq("Billing issue"), eq("I was charged twice")))
                                .thenReturn(classificationResult);
                when(classificationLogRepository.save(any(ClassificationLog.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                // When
                classificationService.processTicketClassification(ticketId);

                // Then
                verify(ticketIngestionClient).getTicketById(ticketId);
                verify(groqApiService).classifyTicket("Billing issue", "I was charged twice");

                ArgumentCaptor<ClassificationLog> logCaptor = ArgumentCaptor.forClass(ClassificationLog.class);
                verify(classificationLogRepository).save(logCaptor.capture());

                ClassificationLog savedLog = logCaptor.getValue();
                assertThat(savedLog.getTicketId()).isEqualTo(ticketId);
                assertThat(savedLog.getCategory()).isEqualTo(TicketCategory.BILLING);
                assertThat(savedLog.getConfidenceScore()).isEqualByComparingTo(BigDecimal.valueOf(0.95));

                ArgumentCaptor<TicketClassifiedEvent> eventCaptor = ArgumentCaptor
                                .forClass(TicketClassifiedEvent.class);
                verify(rabbitMQPublisher).publishClassifiedEvent(eventCaptor.capture());

                TicketClassifiedEvent publishedEvent = eventCaptor.getValue();
                assertThat(publishedEvent.getTicketId()).isEqualTo(ticketId);
                assertThat(publishedEvent.getCategory()).isEqualTo("BILLING");
                assertThat(publishedEvent.getConfidence()).isEqualByComparingTo(BigDecimal.valueOf(0.95));
        }

        @Test
        @SuppressWarnings("null") // JpaRepository.save() never returns null
        void testProcessTicketClassification_TechSupport() {
                // Given
                Long ticketId = 2L;
                TicketDto ticket = TicketDto.builder()
                                .id(ticketId)
                                .subject("App crashes on startup")
                                .description("The application crashes immediately after opening")
                                .userEmail("user@example.com")
                                .build();

                Map<String, Object> classificationResult = Map.of(
                                "category", TicketCategory.TECH_SUPPORT,
                                "confidence", BigDecimal.valueOf(0.88),
                                "rawResponse", "{\"category\":\"TECH_SUPPORT\",\"confidence\":0.88}");

                when(ticketIngestionClient.getTicketById(ticketId)).thenReturn(ticket);
                when(groqApiService.classifyTicket(any(), any())).thenReturn(classificationResult);
                when(classificationLogRepository.save(any(ClassificationLog.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                // When
                classificationService.processTicketClassification(ticketId);

                // Then
                ArgumentCaptor<ClassificationLog> logCaptor = ArgumentCaptor.forClass(ClassificationLog.class);
                verify(classificationLogRepository).save(logCaptor.capture());

                ClassificationLog savedLog = logCaptor.getValue();
                assertThat(savedLog.getCategory()).isEqualTo(TicketCategory.TECH_SUPPORT);
        }
}
