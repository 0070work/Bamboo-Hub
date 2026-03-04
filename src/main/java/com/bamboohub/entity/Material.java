package com.bamboohub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("material")
public class Material {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 材料名称
     */
    private String name;
    
    /**
     * 材料类型
     */
    private String type;
    
    /**
     * 品牌
     */
    private String brand;
    
    /**
     * 颜色
     */
    private String color;
    
    /**
     * 重量(kg)
     */
    private BigDecimal weight;
    
    /**
     * 熔点(°C)
     */
    @TableField(value = "melting_point")
    private BigDecimal meltingPoint;
    
    /**
     * 直径(mm)
     */
    private BigDecimal diameter;
    
    /**
     * 库存数量
     */
    @TableField(value = "stock_quantity")
    private Integer stockQuantity;
    
    /**
     * 单价
     */
    @TableField(value = "unit_price")
    private BigDecimal unitPrice;
    
    /**
     * 供应商ID
     */
    @TableField(value = "supplier_id")
    private Long supplierId;
    
    /**
     * 描述
     */
    private String description;
    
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
    private Byte deleted;
}



