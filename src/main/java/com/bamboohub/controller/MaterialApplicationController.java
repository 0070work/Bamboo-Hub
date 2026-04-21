package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bamboohub.entity.MaterialApplication;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import com.bamboohub.entity.Project;
import com.bamboohub.service.MaterialApplicationService;
import com.bamboohub.service.InventoryRecordService;
import com.bamboohub.service.MaterialService;
import com.bamboohub.service.ProjectService;
import com.bamboohub.dto.ApplicationDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 材料申请控制器
 * 提供材料申请提交、审批、查询等功能的REST API接口
 *
 * @author bamboohub
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/application")
public class MaterialApplicationController {

    @Autowired
    private MaterialApplicationService materialApplicationService;

    @Autowired
    private InventoryRecordService inventoryRecordService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private ProjectService projectService;

    /**
     * 将 MaterialApplication 实体转换为 ApplicationDTO
     */
    private ApplicationDTO convertToDTO(MaterialApplication application) {
        ApplicationDTO dto = new ApplicationDTO();
        dto.setId(application.getId());
        dto.setMaterialName(getMaterialNameById(application.getMaterialId()));
        dto.setApplicant(getUserNameById(application.getUserId()));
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
        } else if ("completed".equals(status)) {
            dto.setStatus("已完成");
        } else {
            dto.setStatus(status);
        }
        dto.setReason(application.getApplicationReason());
        dto.setComment(application.getRemark());
        dto.setCreateTime(application.getCreateTime());
        return dto;
    }

    /**
     * 将中文状态转换为英文状态
     */
    private String convertStatusToEnglish(String chineseStatus) {
        switch (chineseStatus) {
            case "待审批":
                return "pending";
            case "已批准":
                return "approved";
            case "已拒绝":
                return "rejected";
            case "已完成":
                return "completed";
            default:
                return chineseStatus;
        }
    }

    /**
     * 根据材料 ID 获取材料名称
     */
    private String getMaterialNameById(Long materialId) {
        if (materialId == null) {
            return "未知材料";
        }
        try {
            Material material = materialService.getById(materialId);
            return material != null ? material.getName() : "未知材料";
        } catch (Exception e) {
            return "材料-" + materialId;
        }
    }

    /**
     * 根据用户 ID 获取用户名
     */
    private String getUserNameById(Long userId) {
        if (userId == null) {
            return "未知用户";
        }
        // 简化处理，实际应该从 UserService 查询
        return "用户-" + userId;
    }

    /**
     * 根据项目 ID 获取项目名称
     */
    private String getProjectNameById(Long projectId) {
        if (projectId == null) {
            return "未知项目";
        }
        try {
            Project project = projectService.getById(projectId);
            return project != null ? project.getName() : "未知项目";
        } catch (Exception e) {
            return "项目-" + projectId;
        }
    }

    /**
     * 分页查询申请列表（管理员）
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer limit,
                                   @RequestParam(required = false) Long userId,
                                   @RequestParam(required = false) String status,
                                   @RequestParam(required = false) String materialName,
                                   @RequestParam(required = false) String projectName,
                                   @RequestParam(required = false) String applicant,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) String startDate,
                                   @RequestParam(required = false) String endDate) {
        Page<MaterialApplication> pageParam = new Page<>(page, limit);
        QueryWrapper<MaterialApplication> queryWrapper = new QueryWrapper<>();

        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }

        if (status != null && !status.isEmpty()) {
            // 将中文状态转换为英文状态进行查询
            String dbStatus = convertStatusToEnglish(status);
            queryWrapper.eq("status", dbStatus);
        }
        
        // 日期范围筛选
        if (startDate != null && !startDate.isEmpty()) {
            queryWrapper.ge("create_time", startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            queryWrapper.le("create_time", endDate + " 23:59:59");
        }

        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("create_time");

        Page<MaterialApplication> result = materialApplicationService.page(pageParam, queryWrapper);

        // 转换为DTO并进行内存筛选（支持材料名称、项目名称、申请人模糊搜索）
        List<ApplicationDTO> dtoList = result.getRecords().stream()
            .map(this::convertToDTO)
            .filter(dto -> {
                // 关键词模糊搜索（匹配材料名称、项目名称、申请人）
                if (keyword != null && !keyword.isEmpty()) {
                    String lowerKeyword = keyword.toLowerCase();
                    boolean matches = (dto.getMaterialName() != null && dto.getMaterialName().toLowerCase().contains(lowerKeyword)) ||
                            (dto.getProjectName() != null && dto.getProjectName().toLowerCase().contains(lowerKeyword)) ||
                            (dto.getApplicant() != null && dto.getApplicant().toLowerCase().contains(lowerKeyword)) ||
                            (dto.getId() != null && dto.getId().toString().contains(keyword));
                    if (!matches) return false;
                }
                
                // 材料名称模糊搜索
                if (materialName != null && !materialName.isEmpty()) {
                    if (dto.getMaterialName() == null || !dto.getMaterialName().toLowerCase().contains(materialName.toLowerCase())) {
                        return false;
                    }
                }
                
                // 项目名称模糊搜索
                if (projectName != null && !projectName.isEmpty()) {
                    if (dto.getProjectName() == null || !dto.getProjectName().toLowerCase().contains(projectName.toLowerCase())) {
                        return false;
                    }
                }
                
                // 申请人模糊搜索
                if (applicant != null && !applicant.isEmpty()) {
                    if (dto.getApplicant() == null || !dto.getApplicant().toLowerCase().contains(applicant.toLowerCase())) {
                        return false;
                    }
                }
                
                return true;
            })
            .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", dtoList);
        response.put("count", dtoList.size());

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
        // 简化处理，使用固定值 1 作为用户ID
        Long userId = 1L;

        Page<MaterialApplication> pageParam = new Page<>(page, limit);
        QueryWrapper<MaterialApplication> queryWrapper = new QueryWrapper<>();

        // 只查询当前用户的申请
        queryWrapper.eq("user_id", userId);

        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }

        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("create_time");

        Page<MaterialApplication> result = materialApplicationService.page(pageParam, queryWrapper);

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
            MaterialApplication application = new MaterialApplication();

            // 设置申请人（简化处理，使用固定值）
            application.setUserId(1L);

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
                application.setQuantity(new BigDecimal(requestData.get("quantity").toString()));
            }

            if (requestData.containsKey("unit")) {
                application.setUnit((String) requestData.get("unit"));
            }

            if (requestData.containsKey("reason")) {
                application.setApplicationReason((String) requestData.get("reason"));
            }

            boolean result = materialApplicationService.save(application);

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
    public Map<String, Object> approve(@RequestBody MaterialApplication application) {
        // 更新申请状态和备注
        MaterialApplication existingApplication = materialApplicationService.getById(application.getId());
        if (existingApplication != null) {
            existingApplication.setStatus(application.getStatus());
            existingApplication.setRemark(application.getRemark());

            // 设置审批人ID和审批时间（简化处理，使用固定值1作为当前用户ID）
            existingApplication.setApproverId(1L);
            existingApplication.setApproveTime(java.time.LocalDateTime.now());

            // 如果审批通过，创建出库记录
            boolean createInventoryRecord = false;
            if ("approved".equals(application.getStatus())) {
                createInventoryRecord = true;
            }

            boolean result = materialApplicationService.updateById(existingApplication);

            // 审批通过且更新成功时，创建库存记录并更新相关数据
            if (result && createInventoryRecord) {
                // 1. 创建出库记录
                InventoryRecord inventoryRecord = new InventoryRecord();
                inventoryRecord.setMaterialId(existingApplication.getMaterialId());
                inventoryRecord.setType("consume");
                inventoryRecord.setQuantity(existingApplication.getQuantity());
                inventoryRecord.setUnit(existingApplication.getUnit());
                inventoryRecord.setProjectId(existingApplication.getProjectId());
                inventoryRecord.setOperatorId(1L);
                inventoryRecord.setApplicantId(existingApplication.getUserId());
                inventoryRecord.setRemark("申请审批通过自动生成");
                inventoryRecord.setStatus("in_use");
                inventoryRecord.setConsumedQuantity(BigDecimal.ZERO);
                inventoryRecord.setReturnedQuantity(BigDecimal.ZERO);
                inventoryRecord.setScrappedQuantity(BigDecimal.ZERO);

                // 保存库存记录
                inventoryRecordService.save(inventoryRecord);

                // 2. 更新申请表单的出库相关信息
                existingApplication.setActualQuantity(existingApplication.getQuantity());
                existingApplication.setInventoryRecordId(inventoryRecord.getId());
                existingApplication.setCompleteTime(java.time.LocalDateTime.now());
                // 保持状态为 approved，不改为 completed
                materialApplicationService.updateById(existingApplication);

                // 3. 更新项目的实际消耗
                if (existingApplication.getProjectId() != null) {
                    Project project = projectService.getById(existingApplication.getProjectId());
                    Material material = materialService.getById(existingApplication.getMaterialId());
                    if (project != null && material != null) {
                        // 计算消耗金额 = 数量 * 单价
                        BigDecimal consumptionAmount = existingApplication.getQuantity()
                            .multiply(material.getUnitPrice() != null ? material.getUnitPrice() : BigDecimal.ZERO);

                        // 累加到项目实际消耗
                        BigDecimal newActualCost = project.getActualCost() != null ?
                            project.getActualCost().add(consumptionAmount) : consumptionAmount;
                        project.setActualCost(newActualCost);
                        projectService.updateById(project);
                    }
                }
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
