package com.example.material.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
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
     * 库存数量
     */
    private Integer stockQuantity;
    
    /**
     * 单价
     */
    private BigDecimal unitPrice;
    
    /**
     * 供应商ID
     */
    private Long supplierId;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 是否删除(0:未删除, 1:已删除)
     */
    @TableLogic
    private Integer deleted;
}