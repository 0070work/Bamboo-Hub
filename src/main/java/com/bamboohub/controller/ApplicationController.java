package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bamboohub.entity.Application;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.service.ApplicationService;
import com.bamboohub.service.InventoryRecordService;
import com.bamboohub.dto.ApplicationDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/application")
public class ApplicationController {
    
    /**
     * 将Application实体转换为ApplicationDTO
     */
    private ApplicationDTO convertToDTO(Application application) {
        ApplicationDTO dto = new ApplicationDTO();
        dto.setId(application.getId());
        dto.setMaterialName(getMaterialNameById(application.getMaterialId()));
        dto.setApplicant(application.getApplicant());
        dto.setProjectName(getProjectNameById(application.getProjectId()));
        dto.setQuantity(application.getQuantity());
        dto.setUnit(application.getUnit());
        // 转换状态值为中文
        String status = application.getStatus();
        if ("pending".equals(status)) {
            dto.setStatus("待审批");
        } else if ("approved".equals(status)) {
            dto.setStatus("已批准");
        } else if ("rejected".equals(status)) {
            dto.setStatus("已拒绝");
        } else {
            dto.setStatus(status);
        }
        dto.setReason(application.getApplicationReason());
        dto.setComment(application.getRemark());
        dto.setCreateTime(application.getCreateTime());
        return dto;
    }
    
    /**
     * 根据材料ID获取材料名称（简化实现）
     */
    private String getMaterialNameById(Long materialId) {
        // 实际应该从数据库查询材料名称
        // 这里简化处理，直接返回材料ID的字符串形式
        return "材料-" + materialId;
    }
    
    /**
     * 根据项目ID获取项目名称（简化实现）
     */
    private String getProjectNameById(Long projectId) {
        // 实际应该从数据库查询项目名称
        // 这里简化处理，直接返回项目ID的字符串形式
        return "项目-" + projectId;
    }
    
    @Autowired
    private ApplicationService applicationService;
    
    @Autowired
    private InventoryRecordService inventoryRecordService;
    
    /**
     * 分页查询申请列表（管理员）
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer limit,
                                   @RequestParam(required = false) String applicant,
                                   @RequestParam(required = false) String status) {
        Page<Application> pageParam = new Page<>(page, limit);
        QueryWrapper<Application> queryWrapper = new QueryWrapper<>();
        
        if (applicant != null && !applicant.isEmpty()) {
            queryWrapper.like("applicant", applicant);
        }
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("create_time");
        
        Page<Application> result = applicationService.page(pageParam, queryWrapper);
        
        // 转换为DTO
        List<ApplicationDTO> dtoList = result.getRecords().stream().map(this::convertToDTO).collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", dtoList);
        response.put("count", result.getTotal());
        
        return response;
    }
    
    /**
     * 分页查询我的申请列表（普通用户）
     */
    @GetMapping("/my-list")
    public Map<String, Object> myList(@RequestParam(defaultValue = "1") Integer page,
                                     @RequestParam(defaultValue = "10") Integer limit,
                                     @RequestParam(required = false) String materialName,
                                     @RequestParam(required = false) String status) {
        // 简化处理，使用固定值"user"作为申请人
        String userId = "user";
        
        Page<Application> pageParam = new Page<>(page, limit);
        QueryWrapper<Application> queryWrapper = new QueryWrapper<>();
        
        // 只查询当前用户的申请
        queryWrapper.eq("applicant", userId);
        
        // 材料名称搜索暂时不支持，因为数据库中没有material_name字段
        // if (materialName != null && !materialName.isEmpty()) {
        //     queryWrapper.like("material_name", materialName);
        // }
        
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("create_time");
        
        Page<Application> result = applicationService.page(pageParam, queryWrapper);
        
        // 转换为DTO
        List<ApplicationDTO> dtoList = result.getRecords().stream().map(this::convertToDTO).collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", dtoList);
        response.put("count", result.getTotal());
        
        return response;
    }
    
    /**
     * 提交申请
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Map<String, Object> requestData) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 创建申请实体
            Application application = new Application();
            
            // 设置申请人（简化处理，使用固定值）
            application.setApplicant("user");
            
            // 设置默认状态为待审批
            application.setStatus("pending");
            
            // 映射前端字段到后端实体
            if (requestData.containsKey("materialId")) {
                application.setMaterialId(((Number) requestData.get("materialId")).longValue());
            }
            
            if (requestData.containsKey("projectId")) {
                application.setProjectId(((Number) requestData.get("projectId")).longValue());
            }
            
            if (requestData.containsKey("quantity")) {
                application.setQuantity(((Number) requestData.get("quantity")).intValue());
            }
            
            if (requestData.containsKey("unit")) {
                application.setUnit((String) requestData.get("unit"));
            }
            
            if (requestData.containsKey("reason")) {
                application.setApplicationReason((String) requestData.get("reason"));
            }
            
            boolean result = applicationService.save(application);
            
            if (result) {
                response.put("code", 200);
                response.put("msg", "申请提交成功");
            } else {
                response.put("code", 500);
                response.put("msg", "申请提交失败");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "申请提交失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return response;
    }
    
    /**
     * 审批申请
     */
    @PutMapping("/approve")
    public Map<String, Object> approve(@RequestBody Application application) {
        // 更新申请状态和备注
        Application existingApplication = applicationService.getById(application.getId());
        if (existingApplication != null) {
            existingApplication.setStatus(application.getStatus());
            existingApplication.setRemark(application.getRemark());
            
            // 如果审批通过，创建出库记录
            boolean createInventoryRecord = false;
            if ("approved".equals(application.getStatus())) {
                createInventoryRecord = true;
            }
            
            boolean result = applicationService.updateById(existingApplication);
            
            // 审批通过且更新成功时，创建库存记录
            if (result && createInventoryRecord) {
                // 创建出库记录
                InventoryRecord inventoryRecord = new InventoryRecord();
                inventoryRecord.setMaterialId(existingApplication.getMaterialId());
                // 出库
                inventoryRecord.setType("out");
                inventoryRecord.setQuantity(existingApplication.getQuantity());
                inventoryRecord.setUnit(existingApplication.getUnit());
                inventoryRecord.setProjectId(existingApplication.getProjectId());
                // 简化处理，实际应从JWT获取
                inventoryRecord.setOperator("admin");
                inventoryRecord.setRemark("申请审批通过自动生成");
                
                // 保存库存记录
                inventoryRecordService.save(inventoryRecord);
            }
            
            Map<String, Object> response = new HashMap<>();
            if (result) {
                response.put("code", 200);
                response.put("msg", "审批成功");
            } else {
                response.put("code", 500);
                response.put("msg", "审批失败");
            }
            
            return response;
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 404);
            response.put("msg", "申请记录不存在");
            return response;
        }
    }
}



