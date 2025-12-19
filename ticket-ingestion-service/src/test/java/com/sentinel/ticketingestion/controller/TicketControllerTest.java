package com.sentinel.ticketingestion.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sentinel.ticketingestion.dto.CreateTicketRequest;
import com.sentinel.ticketingestion.dto.TicketResponse;
import com.sentinel.ticketingestion.model.TicketStatus;
import com.sentinel.ticketingestion.service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TicketController.class)
class TicketControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockBean
        private TicketService ticketService;

        @Test
        @SuppressWarnings("null") // JpaRepository.save() never returns null
        void createTicket_WithValidRequest_ShouldReturn201() throws Exception {
                // Given
                CreateTicketRequest request = CreateTicketRequest.builder()
                                .subject("Test Subject")
                                .description("Test Description with enough characters")
                                .userEmail("test@example.com")
                                .build();

                TicketResponse response = TicketResponse.builder()
                                .id(1L)
                                .subject("Test Subject")
                                .description("Test Description with enough characters")
                                .userEmail("test@example.com")
                                .status(TicketStatus.PENDING)
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                when(ticketService.createTicket(any(CreateTicketRequest.class))).thenReturn(response);

                // When & Then
                mockMvc.perform(post("/api/tickets")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.subject").value("Test Subject"))
                                .andExpect(jsonPath("$.status").value("PENDING"));
        }

        @Test
        @SuppressWarnings("null") // JpaRepository.save() never returns null
        void createTicket_WithInvalidEmail_ShouldReturn400() throws Exception {
                // Given
                CreateTicketRequest request = CreateTicketRequest.builder()
                                .subject("Test Subject")
                                .description("Test Description")
                                .userEmail("invalid-email")
                                .build();

                // When & Then
                mockMvc.perform(post("/api/tickets")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void getTicketById_WhenExists_ShouldReturn200() throws Exception {
                // Given
                TicketResponse response = TicketResponse.builder()
                                .id(1L)
                                .subject("Test Subject")
                                .status(TicketStatus.PENDING)
                                .createdAt(LocalDateTime.now())
                                .build();

                when(ticketService.getTicketById(1L)).thenReturn(response);

                // When & Then
                mockMvc.perform(get("/api/tickets/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1));
        }
}
