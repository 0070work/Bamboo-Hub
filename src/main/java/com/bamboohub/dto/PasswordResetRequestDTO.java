package com.bamboohub.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 密码重置申请DTO
 * 用于传输密码重置申请的相关信息
 */
@Data
public class PasswordResetRequestDTO {

    /**
     * 申请ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 状态: pending(待处理)/approved(已批准)/rejected(已拒绝)
     */
    private String status;

    /**
     * 申请时间
     */
    private LocalDateTime requestTime;

    /**
     * 处理时间
     */
    private LocalDateTime processedTime;

    /**
     * 处理人ID
     */
    private Long processedBy;
}
