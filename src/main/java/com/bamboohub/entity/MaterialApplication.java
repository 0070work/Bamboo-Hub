package com.bamboohub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("material_application")
public class MaterialApplication {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 材料ID
     */
    private Long materialId;

    /**
     * 申请人 ID
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 申请数量
     */
    private BigDecimal quantity;

    /**
     * 单位
     */
    private String unit;

    /**
     * 状态: pending(待审批)/approved(已批准)/rejected(已拒绝)/completed(已完成)
     */
    private String status;

    /**
     * 申请理由
     */
    private String applicationReason;

    /**
     * 实际出库数量
     */
    @TableField(value = "actual_quantity")
    private BigDecimal actualQuantity;

    /**
     * 关联库存记录 ID
     */
    @TableField(value = "inventory_record_id")
    private Long inventoryRecordId;

    /**
     * 审批人 ID
     */
    @TableField(value = "approver_id")
    private Long approverId;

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
