package com.bamboohub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("material_application")
public class Application {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 材料ID
     */
    private Long materialId;
    
    /**
     * 申请人
     */
    private String applicant;
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 申请数量
     */
    private Integer quantity;
    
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
    private String applicationReason;
    
    /**
     * 审批人
     */
    private String approver;
    
    /**
     * 审批时间
     */
    @TableField(value = "approve_time")
    private LocalDateTime approveTime;
    
    /**
     * 完成时间
     */
    @TableField(value = "complete_time")
    private LocalDateTime completeTime;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 是否删除(0:未删除, 1:已删除)
     */
    @TableField(value = "is_deleted")
    @TableLogic
    private Integer deleted;
}



