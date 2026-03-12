package com.bamboohub.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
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
     * 批次号
     */
    private String batchNumber;

    /**
     * 生产日期
     */
    private LocalDate productionDate;

    /**
     * 有效期
     */
    private LocalDate expiryDate;

    /**
     * 库位
     */
    private String warehouseLocation;

    /**
     * 类型: purchase(采购入库)/return_in(归还入库)/consume(领用出库)/return_out(项目归还)/scrap(报废)
     */
    private String type;

    /**
     * 数量
     */
    private BigDecimal quantity;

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
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 状态: completed(已完成)/in_use(使用中)/partial_returned(部分归还)/returned(已归还)/scrapped(已报废)
     */
    private String status;

    /**
     * 已消耗数量
     */
    private BigDecimal consumedQuantity;

    /**
     * 已归还数量
     */
    private BigDecimal returnedQuantity;

    /**
     * 已报废数量
     */
    private BigDecimal scrappedQuantity;

    /**
     * 剩余数量（计算属性，用于出库记录）
     */
    private BigDecimal remainingQuantity;

    /**
     * 父记录ID
     */
    private Long parentRecordId;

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
    private Integer deleted;
}
