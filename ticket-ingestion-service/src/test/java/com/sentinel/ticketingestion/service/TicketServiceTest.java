package com.sentinel.ticketingestion.service;

import com.sentinel.ticketingestion.dto.CreateTicketRequest;
import com.sentinel.ticketingestion.dto.TicketResponse;
import com.sentinel.ticketingestion.exception.TicketNotFoundException;
import com.sentinel.ticketingestion.messaging.RabbitMQPublisher;
import com.sentinel.ticketingestion.model.Ticket;
import com.sentinel.ticketingestion.model.TicketStatus;
import com.sentinel.ticketingestion.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private RabbitMQPublisher rabbitMQPublisher;

    @InjectMocks
    private TicketService ticketService;

    private CreateTicketRequest validRequest;
    private Ticket savedTicket;

    @BeforeEach
    void setUp() {
        validRequest = CreateTicketRequest.builder()
                .subject("Test Subject")
                .description("Test Description")
                .userEmail("test@example.com")
                .build();

        savedTicket = Ticket.builder()
                .id(1L)
                .subject("Test Subject")
                .description("Test Description")
                .userEmail("test@example.com")
                .status(TicketStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @SuppressWarnings("null") // JpaRepository.save() never returns null
    void createTicket_ShouldReturnTicketResponse() {
        // Given
        when(ticketRepository.save(any(Ticket.class))).thenReturn(savedTicket);
        doNothing().when(rabbitMQPublisher).publishTicketCreatedEvent(any());

        // When
        TicketResponse response = ticketService.createTicket(validRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getSubject()).isEqualTo("Test Subject");
        assertThat(response.getStatus()).isEqualTo(TicketStatus.PENDING);

        verify(ticketRepository, times(1)).save(any(Ticket.class));
        verify(rabbitMQPublisher, times(1)).publishTicketCreatedEvent(any());
    }

    @Test
    void getTicketById_WhenTicketExists_ShouldReturnTicketResponse() {
        // Given
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(savedTicket));

        // When
        TicketResponse response = ticketService.getTicketById(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        verify(ticketRepository, times(1)).findById(1L);
    }

    @Test
    void getTicketById_WhenTicketNotFound_ShouldThrowException() {
        // Given
        when(ticketRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> ticketService.getTicketById(999L))
                .isInstanceOf(TicketNotFoundException.class)
                .hasMessageContaining("Ticket not found with ID: 999");

        verify(ticketRepository, times(1)).findById(999L);
    }
}
