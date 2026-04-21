package com.bamboohub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bamboohub.entity.InventoryRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface InventoryRecordMapper extends BaseMapper<InventoryRecord> {

    /**
     * 查询材料当前库存
     * @param materialId 材料ID
     * @return 库存数量
     */
    @Select("SELECT COALESCE(SUM(CASE " +
            "WHEN type IN ('purchase', 'return_in') THEN quantity " +
            "WHEN type IN ('consume', 'scrap') THEN -quantity " +
            "ELSE 0 END), 0) " +
            "FROM inventory_record " +
            "WHERE material_id = #{materialId} AND is_deleted = 0")
    BigDecimal selectCurrentStock(@Param("materialId") Long materialId);

    /**
     * 查询库存统计
     * @return 库存统计列表
     */
    @Select("SELECT " +
            "m.id as material_id, " +
            "m.name as material_name, " +
            "m.type as material_type, " +
            "m.brand as material_brand, " +
            "m.unit_price, " +
            "COALESCE(SUM(CASE " +
            "WHEN ir.type IN ('purchase', 'return_in') THEN ir.quantity " +
            "WHEN ir.type IN ('consume', 'scrap') THEN -ir.quantity " +
            "ELSE 0 END), 0) as stock_quantity, " +
            "COALESCE(SUM(CASE " +
            "WHEN ir.type = 'purchase' THEN ir.quantity * ir.unit_price " +
            "WHEN ir.type = 'return_in' THEN ir.quantity * m.unit_price " +
            "WHEN ir.type IN ('consume', 'scrap') THEN -ir.quantity * COALESCE(ir.unit_price, m.unit_price) " +
            "ELSE 0 END), 0) as stock_value " +
            "FROM material m " +
            "LEFT JOIN inventory_record ir ON m.id = ir.material_id AND ir.is_deleted = 0 " +
            "WHERE m.is_deleted = 0 " +
            "GROUP BY m.id, m.name, m.type, m.brand, m.unit_price")
    List<Map<String, Object>> selectStockStatistics();

    /**
     * 查询过期预警
     * @param days 预警天数
     * @return 过期预警列表
     */
    @Select("SELECT ir.*, m.name as material_name, m.type as material_type " +
            "FROM inventory_record ir " +
            "JOIN material m ON ir.material_id = m.id " +
            "WHERE ir.type IN ('purchase', 'return_in') " +
            "AND ir.expiry_date IS NOT NULL " +
            "AND ir.expiry_date > CURDATE() " +
            "AND ir.quantity > 0 " +
            "AND ir.is_deleted = 0 " +
            "AND m.is_deleted = 0 " +
            "AND DATEDIFF(ir.expiry_date, CURDATE()) <= #{days} " +
            "ORDER BY ir.expiry_date ASC")
    List<InventoryRecord> selectExpiryWarning(@Param("days") int days);

    /**
     * 查询项目材料使用情况
     * @param projectId 项目ID
     * @return 项目材料使用列表
     */
    @Select("SELECT " +
            "p.id as project_id, " +
            "p.name as project_name, " +
            "m.id as material_id, " +
            "m.name as material_name, " +
            "m.type as material_type, " +
            "COALESCE(SUM(CASE WHEN ir.type = 'consume' THEN ir.quantity ELSE 0 END), 0) as total_allocated, " +
            "COALESCE(SUM(ir.consumed_quantity), 0) as total_consumed, " +
            "COALESCE(SUM(ir.returned_quantity), 0) as total_returned, " +
            "COALESCE(SUM(ir.scrapped_quantity), 0) as total_scrapped, " +
            "COALESCE(SUM(CASE WHEN ir.type = 'consume' THEN ir.quantity ELSE 0 END), 0) - " +
            "COALESCE(SUM(ir.returned_quantity), 0) - " +
            "COALESCE(SUM(ir.scrapped_quantity), 0) as in_use_quantity " +
            "FROM project p " +
            "LEFT JOIN inventory_record ir ON p.id = ir.project_id AND ir.is_deleted = 0 " +
            "LEFT JOIN material m ON ir.material_id = m.id " +
            "WHERE p.id = #{projectId} AND p.is_deleted = 0 " +
            "GROUP BY p.id, p.name, m.id, m.name, m.type")
    List<Map<String, Object>> selectProjectMaterialUsage(@Param("projectId") Long projectId);

    /**
     * 更新生命周期状态
     * @param id 记录ID
     * @param status 状态
     * @param consumedQty 已消耗数量
     * @param returnedQty 已归还数量
     * @param scrappedQty 已报废数量
     * @return 影响行数
     */
    @Update("UPDATE inventory_record SET " +
            "status = #{status}, " +
            "consumed_quantity = #{consumedQty}, " +
            "returned_quantity = #{returnedQty}, " +
            "scrapped_quantity = #{scrappedQty}, " +
            "update_time = NOW() " +
            "WHERE id = #{id}")
    int updateLifecycleStatus(@Param("id") Long id,
                              @Param("status") String status,
                              @Param("consumedQty") BigDecimal consumedQty,
                              @Param("returnedQty") BigDecimal returnedQty,
                              @Param("scrappedQty") BigDecimal scrappedQty);

    /**
     * 查询项目下的出库记录
     * @param projectId 项目ID
     * @return 出库记录列表
     */
    @Select("SELECT * FROM inventory_record " +
            "WHERE project_id = #{projectId} " +
            "AND type = 'consume' " +
            "AND is_deleted = 0 " +
            "ORDER BY create_time DESC")
    List<InventoryRecord> selectConsumeRecordsByProject(@Param("projectId") Long projectId);

    /**
     * 查询材料的入库记录
     * @param materialId 材料ID
     * @return 入库记录列表
     */
    @Select("SELECT * FROM inventory_record " +
            "WHERE material_id = #{materialId} " +
            "AND type IN ('purchase', 'return_in') " +
            "AND is_deleted = 0 " +
            "ORDER BY create_time DESC")
    List<InventoryRecord> selectInboundRecords(@Param("materialId") Long materialId);

    /**
     * 查询材料的批次库存（按批次号分组）
     * @param materialId 材料ID
     * @return 批次库存列表
     */
    @Select("SELECT " +
            "ir.batch_number as batchNumber, " +
            "ir.production_date as productionDate, " +
            "ir.expiry_date as expiryDate, " +
            "ir.warehouse_location as warehouseLocation, " +
            "COALESCE(SUM(CASE WHEN ir.type IN ('purchase', 'return_in') THEN ir.quantity ELSE 0 END), 0) - " +
            "COALESCE(SUM(CASE WHEN ir.type IN ('consume', 'scrap') THEN ir.quantity ELSE 0 END), 0) as remainingQuantity " +
            "FROM inventory_record ir " +
            "WHERE ir.material_id = #{materialId} " +
            "AND ir.batch_number IS NOT NULL " +
            "AND ir.batch_number != '' " +
            "AND ir.is_deleted = 0 " +
            "GROUP BY ir.batch_number, ir.production_date, ir.expiry_date, ir.warehouse_location " +
            "HAVING remainingQuantity > 0 " +
            "ORDER BY ir.expiry_date ASC, ir.production_date ASC")
    List<Map<String, Object>> selectBatchStockByMaterial(@Param("materialId") Long materialId);
}
