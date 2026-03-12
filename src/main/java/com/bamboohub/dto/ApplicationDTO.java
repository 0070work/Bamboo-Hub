package com.bamboohub.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ApplicationDTO {
    
    private Long id;
    
    /**
     * 材料名称
     */
    private String materialName;
    
    /**
     * 申请人
     */
    private String applicant;
    
    /**
     * 项目名称
     */
    private String projectName;
    
    /**
     * 申请数量
     */
    private BigDecimal quantity;
    
    /**
     * 单位
     */
    private String unit;
    
    /**
     * 状态
     */
    private String status;
    
    /**
     * 申请理由
     */
    private String reason;
    
    /**
     * 审批意见
     */
    private String comment;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}



