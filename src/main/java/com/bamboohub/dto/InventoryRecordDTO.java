package com.bamboohub.dto;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InventoryRecordDTO {

    private Long id;

    /**
     * 材料ID
     */
    private Long materialId;

    /**
     * 材料名称
     */
    private String materialName;

    /**
     * 类型
     */
    private String type;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 单位
     */
    private String unit;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 总价（计算属性）
     */
    private BigDecimal totalPrice;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 操作员ID
     */
    private Long operatorId;

    /**
     * 操作员名称
     */
    private String operatorName;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 是否删除(0:未删除, 1:已删除)
     */
    @TableLogic
    private Integer deleted;

    /**
     * 仓库位置
     */
    private String warehouseLocation;
}
