package com.bamboohub.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PasswordResetRequestDTO {
    private Long id;
    private Long userId;
    private String username;
    private String email;
    private String phone;
    private String status;
    private LocalDateTime requestTime;
    private LocalDateTime processedTime;
    private Long processedBy;
}
