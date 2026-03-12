package com.bamboohub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("inventory_record")
public class InventoryRecord {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 材料 ID
     */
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
     * 库位
     */
    @TableField(value = "warehouse_location")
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
    @TableField(value = "unit_price")
    private BigDecimal unitPrice;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 操作员 ID
     */
    @TableField(value = "operator_id")
    private Long operatorId;

    /**
     * 申请人ID（领用时）
     */
    @TableField(value = "applicant_id")
    private Long applicantId;

    /**
     * 状态: completed(已完成)/in_use(使用中)/partial_returned(部分归还)/returned(已归还)/scrapped(已报废)
     */
    private String status;

    /**
     * 已消耗数量（出库后累计使用）
     */
    @TableField(value = "consumed_quantity")
    private BigDecimal consumedQuantity;

    /**
     * 已归还数量（出库后累计归还）
     */
    @TableField(value = "returned_quantity")
    private BigDecimal returnedQuantity;

    /**
     * 已报废数量
     */
    @TableField(value = "scrapped_quantity")
    private BigDecimal scrappedQuantity;

    /**
     * 父记录ID（归还/报废时关联原出库记录）
     */
    @TableField(value = "parent_record_id")
    private Long parentRecordId;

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

    /**
     * 总价（计算属性，不存储在数据库）
     */
    @TableField(exist = false)
    private BigDecimal totalPrice;

    /**
     * 获取剩余数量（用于出库记录）
     * @return 剩余数量
     */
    public BigDecimal getRemainingQuantity() {
        if (quantity == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal consumed = consumedQuantity != null ? consumedQuantity : BigDecimal.ZERO;
        BigDecimal returned = returnedQuantity != null ? returnedQuantity : BigDecimal.ZERO;
        BigDecimal scrapped = scrappedQuantity != null ? scrappedQuantity : BigDecimal.ZERO;
        return quantity.subtract(consumed).subtract(returned).subtract(scrapped);
    }

    /**
     * 更新生命周期状态
     */
    public void updateLifecycleStatus() {
        BigDecimal remaining = getRemainingQuantity();
        BigDecimal consumed = consumedQuantity != null ? consumedQuantity : BigDecimal.ZERO;
        BigDecimal returned = returnedQuantity != null ? returnedQuantity : BigDecimal.ZERO;
        BigDecimal scrapped = scrappedQuantity != null ? scrappedQuantity : BigDecimal.ZERO;

        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            if (returned.compareTo(BigDecimal.ZERO) > 0 && consumed.compareTo(BigDecimal.ZERO) == 0 && scrapped.compareTo(BigDecimal.ZERO) == 0) {
                status = "returned";
            } else if (scrapped.compareTo(BigDecimal.ZERO) > 0 && consumed.compareTo(BigDecimal.ZERO) == 0 && returned.compareTo(BigDecimal.ZERO) == 0) {
                status = "scrapped";
            } else {
                status = "completed";
            }
        } else {
            if (consumed.compareTo(BigDecimal.ZERO) > 0 || returned.compareTo(BigDecimal.ZERO) > 0 || scrapped.compareTo(BigDecimal.ZERO) > 0) {
                status = "partial_returned";
            } else {
                status = "in_use";
            }
        }
    }
}
