package com.bamboohub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("inventory_batch")
public class InventoryBatch {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 材料 ID
     */
    @TableField(value = "material_id")
    private Long materialId;
    
    /**
     * 批次号
     */
    @TableField(value = "batch_number")
    private String batchNumber;
    
    /**
     * 生产日期
     */
    @TableField(value = "production_date")
    private LocalDate productionDate;
    
    /**
     * 有效期
     */
    @TableField(value = "expiry_date")
    private LocalDate expiryDate;
    
    /**
     * 批次库存数量
     */
    @TableField(value = "quantity")
    private Integer quantity;
    
    /**
     * 库位
     */
    @TableField(value = "warehouse_location")
    private String warehouseLocation;
    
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
     * 是否删除 (0:未删除，1:已删除)
     */
    @TableField(value = "is_deleted")
    @TableLogic
    private Byte deleted;
}
