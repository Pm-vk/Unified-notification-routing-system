package com.developerprashant.notificationrouter.controller;

import com.developerprashant.notificationrouter.dto.NotificationRequest;
import com.developerprashant.notificationrouter.dto.NotificationResponse;
import com.developerprashant.notificationrouter.entity.NotificationChannel;
import com.developerprashant.notificationrouter.exception.UserNotFoundException;
import com.developerprashant.notificationrouter.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private NotificationService notificationService;

    @Test
    void testSendNotification_Success() throws Exception {
        // Arrange
        NotificationRequest request = NotificationRequest.builder()
                .userId("1")
                .title("Order Confirmed")
                .body("Your order has been shipped successfully")
                .channels(List.of(NotificationChannel.EMAIL))
                .build();

        NotificationResponse response = NotificationResponse.builder()
                .message("Notification routing process completed. Successful: [EMAIL]")
                .successfulChannels(List.of(NotificationChannel.EMAIL))
                .failedChannels(Collections.emptyList())
                .skippedChannels(Collections.emptyList())
                .timestamp(LocalDateTime.now())
                .build();

        when(notificationService.sendNotification(any(NotificationRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(response.getMessage()))
                .andExpect(jsonPath("$.successfulChannels[0]").value("EMAIL"))
                .andExpect(jsonPath("$.failedChannels").isEmpty())
                .andExpect(jsonPath("$.skippedChannels").isEmpty());
    }

    @Test
    void testSendNotification_ValidationFailure_EmptyFields() throws Exception {
        // Arrange with blank fields
        NotificationRequest request = NotificationRequest.builder()
                .userId("")
                .title("")
                .body("")
                .channels(Collections.emptyList())
                .build();

        // Act & Assert (Should fail validation and return 400 Bad Request)
        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.fieldErrors.userId").exists())
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.body").exists())
                .andExpect(jsonPath("$.fieldErrors.channels").exists());
    }

    @Test
    void testSendNotification_UserNotFound() throws Exception {
        // Arrange
        NotificationRequest request = NotificationRequest.builder()
                .userId("999")
                .title("Order Confirmed")
                .body("Body message")
                .channels(List.of(NotificationChannel.EMAIL))
                .build();

        when(notificationService.sendNotification(any(NotificationRequest.class)))
                .thenThrow(new UserNotFoundException("User not found with ID: 999"));

        // Act & Assert (Should trigger global handler mapping exception to 404 Not Found)
        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("User Not Found"))
                .andExpect(jsonPath("$.message").value("User not found with ID: 999"));
    }
}
