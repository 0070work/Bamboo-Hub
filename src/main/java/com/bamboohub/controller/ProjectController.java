package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bamboohub.entity.Project;
import com.bamboohub.entity.MaterialApplication;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import com.bamboohub.service.ProjectService;
import com.bamboohub.service.MaterialApplicationService;
import com.bamboohub.service.InventoryRecordService;
import com.bamboohub.service.MaterialService;
import com.bamboohub.service.UserService;
import com.bamboohub.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * 项目控制器
 * 提供项目管理、项目材料关联等功能的REST API接口
 *
 * @author bamboohub
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/project")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    /**
     * 将英文状态转换为中文状态
     */
    private String convertStatusToChinese(String status) {
        switch (status) {
            case "in_progress":
                return "进行中";
            case "completed":
                return "已完成";
            case "paused":
                return "已暂停";
            case "planning":
                return "规划中";
            default:
                return status;
        }
    }

    @Autowired
    private MaterialApplicationService materialApplicationService;

    @Autowired
    private InventoryRecordService inventoryRecordService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private UserService userService;

    /**
     * 获取当前用户关联的项目列表
     */
    @GetMapping("/my-projects")
    public Map<String, Object> getMyProjects(@RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer limit,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String keyword,
                                            HttpServletRequest request) {
        // 从请求头获取真实用户ID
        Long userId = getCurrentUserId(request);
        String username = getCurrentUsername(request);

        // 1. 获取用户关联的所有项目ID
        List<Long> projectIds = new ArrayList<>();

        // 从耗材申请表获取
        QueryWrapper<MaterialApplication> appQueryWrapper = new QueryWrapper<>();
        appQueryWrapper.eq("user_id", userId);
        appQueryWrapper.eq("is_deleted", 0);
        appQueryWrapper.isNotNull("project_id");
        List<MaterialApplication> applications = materialApplicationService.list(appQueryWrapper);
        for (MaterialApplication app : applications) {
            if (app.getProjectId() != null && !projectIds.contains(app.getProjectId())) {
                projectIds.add(app.getProjectId());
            }
        }

        // 从库存记录表获取
        QueryWrapper<InventoryRecord> recordQueryWrapper = new QueryWrapper<>();
        recordQueryWrapper.eq("applicant_id", userId);
        recordQueryWrapper.eq("is_deleted", 0);
        recordQueryWrapper.isNotNull("project_id");
        List<InventoryRecord> records = inventoryRecordService.list(recordQueryWrapper);
        for (InventoryRecord record : records) {
            if (record.getProjectId() != null && !projectIds.contains(record.getProjectId())) {
                projectIds.add(record.getProjectId());
            }
        }

        // 从项目表manager字段获取（用户作为项目负责人的项目）
        QueryWrapper<Project> managerQueryWrapper = new QueryWrapper<>();
        managerQueryWrapper.eq("manager", username);
        managerQueryWrapper.eq("is_deleted", 0);
        List<Project> managedProjects = projectService.list(managerQueryWrapper);
        for (Project project : managedProjects) {
            if (!projectIds.contains(project.getId())) {
                projectIds.add(project.getId());
            }
        }

        // 如果没有关联项目，返回空列表
        if (projectIds.isEmpty()) {
            Map<String, Object> emptyResponse = new HashMap<>();
            emptyResponse.put("code", 200);
            emptyResponse.put("msg", "success");
            emptyResponse.put("data", new ArrayList<>());
            emptyResponse.put("count", 0);
            return emptyResponse;
        }

        // 2. 查询项目列表
        Page<Project> pageParam = new Page<>(page, limit);
        QueryWrapper<Project> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", projectIds);
        queryWrapper.eq("is_deleted", 0);

        // 状态筛选
        if (status != null && !status.isEmpty()) {
            queryWrapper.and(qw -> {
                qw.eq("status", status)
                  .or()
                  .eq("status", convertStatusToChinese(status));
            });
        }

        // 关键词搜索（项目名称）
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.like("name", keyword);
        }

        queryWrapper.orderByDesc("create_time");
        Page<Project> result = projectService.page(pageParam, queryWrapper);

        // 3. 组装返回数据，添加用户的统计信息
        List<Map<String, Object>> dataList = new ArrayList<>();
        for (Project project : result.getRecords()) {
            Map<String, Object> projectMap = new HashMap<>();
            projectMap.put("id", project.getId());
            projectMap.put("name", project.getName());
            projectMap.put("description", project.getDescription());
            projectMap.put("status", convertStatusToChinese(project.getStatus()));
            projectMap.put("manager", project.getManager());
            projectMap.put("budget", project.getBudget());
            projectMap.put("actualCost", project.getActualCost());
            projectMap.put("startDate", project.getStartDate());
            projectMap.put("endDate", project.getEndDate());
            projectMap.put("createTime", project.getCreateTime());

            // 计算用户的申请数
            QueryWrapper<MaterialApplication> myAppQuery = new QueryWrapper<>();
            myAppQuery.eq("project_id", project.getId());
            myAppQuery.eq("user_id", userId);
            myAppQuery.eq("is_deleted", 0);
            long myApplicationCount = materialApplicationService.count(myAppQuery);
            projectMap.put("myApplicationCount", myApplicationCount);

            // 计算用户的耗材使用量
            QueryWrapper<InventoryRecord> myConsumptionQuery = new QueryWrapper<>();
            myConsumptionQuery.eq("project_id", project.getId());
            myConsumptionQuery.eq("applicant_id", userId);
            myConsumptionQuery.eq("type", "consume");
            myConsumptionQuery.eq("is_deleted", 0);
            List<InventoryRecord> myRecords = inventoryRecordService.list(myConsumptionQuery);
            BigDecimal myTotalConsumption = BigDecimal.ZERO;
            for (InventoryRecord record : myRecords) {
                myTotalConsumption = myTotalConsumption.add(record.getQuantity());
            }
            projectMap.put("myTotalConsumption", myTotalConsumption);

            dataList.add(projectMap);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", dataList);
        response.put("count", result.getTotal());

        return response;
    }

    /**
     * 从请求头获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            try {
                return Long.parseLong(authorizationHeader.substring(7));
            } catch (NumberFormatException e) {
                // 解析失败时默认返回1
            }
        }
        return 1L;
    }

    /**
     * 从请求头获取当前用户名
     */
    private String getCurrentUsername(HttpServletRequest request) {
        Long userId = getCurrentUserId(request);
        User user = userService.getById(userId);
        return user != null ? user.getRealName() : "未知用户";
    }

    /**
     * 获取项目耗材使用详情
     */
    @GetMapping("/{id}/material-usage")
    public Map<String, Object> getMaterialUsage(@PathVariable Long id) {
        // 简化处理，使用固定值 1 作为用户ID
        Long userId = 1L;

        // 检查项目是否存在
        Project project = projectService.getById(id);
        if (project == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 404);
            response.put("msg", "项目不存在");
            return response;
        }

        // 1. 项目基本信息
        Map<String, Object> projectInfo = new HashMap<>();
        projectInfo.put("id", project.getId());
        projectInfo.put("name", project.getName());
        projectInfo.put("description", project.getDescription());
        projectInfo.put("status", convertStatusToChinese(project.getStatus()));
        projectInfo.put("manager", project.getManager());
        projectInfo.put("budget", project.getBudget());
        projectInfo.put("startDate", project.getStartDate());
        projectInfo.put("endDate", project.getEndDate());
        projectInfo.put("createTime", project.getCreateTime());

        // 2. 统计信息
        // 总申请数
        QueryWrapper<MaterialApplication> totalAppQuery = new QueryWrapper<>();
        totalAppQuery.eq("project_id", id);
        totalAppQuery.eq("is_deleted", 0);
        long totalApplications = materialApplicationService.count(totalAppQuery);

        // 我的申请数
        QueryWrapper<MaterialApplication> myAppQuery = new QueryWrapper<>();
        myAppQuery.eq("project_id", id);
        myAppQuery.eq("user_id", userId);
        myAppQuery.eq("is_deleted", 0);
        long myApplications = materialApplicationService.count(myAppQuery);

        // 项目总消耗
        QueryWrapper<InventoryRecord> totalConsumptionQuery = new QueryWrapper<>();
        totalConsumptionQuery.eq("project_id", id);
        totalConsumptionQuery.eq("type", "consume");
        totalConsumptionQuery.eq("is_deleted", 0);
        List<InventoryRecord> totalRecords = inventoryRecordService.list(totalConsumptionQuery);
        BigDecimal totalConsumption = BigDecimal.ZERO;
        for (InventoryRecord record : totalRecords) {
            totalConsumption = totalConsumption.add(record.getQuantity());
        }

        // 我的消耗量
        QueryWrapper<InventoryRecord> myConsumptionQuery = new QueryWrapper<>();
        myConsumptionQuery.eq("project_id", id);
        myConsumptionQuery.eq("applicant_id", userId);
        myConsumptionQuery.eq("type", "consume");
        myConsumptionQuery.eq("is_deleted", 0);
        List<InventoryRecord> myConsumptionRecords = inventoryRecordService.list(myConsumptionQuery);
        BigDecimal myConsumption = BigDecimal.ZERO;
        for (InventoryRecord record : myConsumptionRecords) {
            myConsumption = myConsumption.add(record.getQuantity());
        }

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalApplications", totalApplications);
        statistics.put("myApplications", myApplications);
        statistics.put("totalConsumption", totalConsumption);
        statistics.put("myConsumption", myConsumption);

        // 3. 耗材使用明细
        // 按材料分组统计
        Map<Long, Map<String, Object>> materialUsageMap = new HashMap<>();

        // 项目总用量
        for (InventoryRecord record : totalRecords) {
            Long materialId = record.getMaterialId();
            if (!materialUsageMap.containsKey(materialId)) {
                Material material = materialService.getById(materialId);
                Map<String, Object> usage = new HashMap<>();
                usage.put("materialId", materialId);
                usage.put("materialName", material != null ? material.getName() : "未知材料");
                usage.put("type", material != null ? material.getType() : "-");
                usage.put("color", material != null ? material.getColor() : "-");
                usage.put("totalQuantity", BigDecimal.ZERO);
                usage.put("myQuantity", BigDecimal.ZERO);
                usage.put("unit", record.getUnit());
                materialUsageMap.put(materialId, usage);
            }
            Map<String, Object> usage = materialUsageMap.get(materialId);
            BigDecimal currentTotal = (BigDecimal) usage.get("totalQuantity");
            usage.put("totalQuantity", currentTotal.add(record.getQuantity()));
        }

        // 我的用量
        for (InventoryRecord record : myConsumptionRecords) {
            Long materialId = record.getMaterialId();
            if (!materialUsageMap.containsKey(materialId)) {
                Material material = materialService.getById(materialId);
                Map<String, Object> usage = new HashMap<>();
                usage.put("materialId", materialId);
                usage.put("materialName", material != null ? material.getName() : "未知材料");
                usage.put("type", material != null ? material.getType() : "-");
                usage.put("color", material != null ? material.getColor() : "-");
                usage.put("totalQuantity", BigDecimal.ZERO);
                usage.put("myQuantity", BigDecimal.ZERO);
                usage.put("unit", record.getUnit());
                materialUsageMap.put(materialId, usage);
            }
            Map<String, Object> usage = materialUsageMap.get(materialId);
            BigDecimal currentMy = (BigDecimal) usage.get("myQuantity");
            usage.put("myQuantity", currentMy.add(record.getQuantity()));
        }

        List<Map<String, Object>> materialUsage = new ArrayList<>(materialUsageMap.values());

        // 4. 组装返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("project", projectInfo);
        data.put("statistics", statistics);
        data.put("materialUsage", materialUsage);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", data);

        return response;
    }

    /**
     * 分页查询项目列表
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer limit,
                                   @RequestParam(required = false) String name,
                                   @RequestParam(required = false) String status,
                                   @RequestParam(required = false) String startDate,
                                   @RequestParam(required = false) String endDate) {
        Page<Project> pageParam = new Page<>(page, limit);
        QueryWrapper<Project> queryWrapper = new QueryWrapper<>();

        if (name != null && !name.isEmpty()) {
            queryWrapper.like("name", name);
        }

        if (status != null && !status.isEmpty()) {
            // 状态可能是英文或中文，需要同时匹配
            queryWrapper.and(qw -> {
                qw.eq("status", status)
                  .or()
                  .eq("status", convertStatusToChinese(status));
            });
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

        Page<Project> result = projectService.page(pageParam, queryWrapper);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", result.getRecords());
        response.put("count", result.getTotal());

        return response;
    }

    /**
     * 根据ID获取项目详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Project project = projectService.getById(id);

        if (project != null) {
            // 计算实际消耗量
            QueryWrapper<InventoryRecord> inventoryQueryWrapper = new QueryWrapper<>();
            inventoryQueryWrapper.eq("project_id", id);
            // 只统计出库记录
            inventoryQueryWrapper.eq("type", "consume");
            inventoryQueryWrapper.eq("is_deleted", 0);

            BigDecimal totalConsumption = BigDecimal.ZERO;
            List<InventoryRecord> consumptionRecords = inventoryRecordService.list(inventoryQueryWrapper);
            for (InventoryRecord record : consumptionRecords) {
                totalConsumption = totalConsumption.add(record.getQuantity());
            }

            // 设置实际消耗量
            project.setActualCost(totalConsumption);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", project);

        return response;
    }

    /**
     * 获取项目统计信息
     */
    @GetMapping("/{id}/statistics")
    public Map<String, Object> getStatistics(@PathVariable Long id) {
        // 检查项目是否存在
        Project project = projectService.getById(id);
        if (project == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 404);
            response.put("msg", "项目不存在");
            return response;
        }

        // 统计项目相关的申请信息
        QueryWrapper<MaterialApplication> applicationQueryWrapper = new QueryWrapper<>();
        applicationQueryWrapper.eq("project_id", id);
        applicationQueryWrapper.eq("is_deleted", 0);

        // 总申请数
        long totalApplications = materialApplicationService.count(applicationQueryWrapper);

        // 未审批申请数
        QueryWrapper<MaterialApplication> pendingQueryWrapper = new QueryWrapper<>();
        pendingQueryWrapper.eq("project_id", id);
        pendingQueryWrapper.eq("status", "pending");
        pendingQueryWrapper.eq("is_deleted", 0);
        long pendingApplications = materialApplicationService.count(pendingQueryWrapper);

        // 已批准申请数
        QueryWrapper<MaterialApplication> approvedQueryWrapper = new QueryWrapper<>();
        approvedQueryWrapper.eq("project_id", id);
        approvedQueryWrapper.eq("status", "approved");
        approvedQueryWrapper.eq("is_deleted", 0);
        long approvedApplications = materialApplicationService.count(approvedQueryWrapper);

        // 统计项目相关的库存消耗信息
        QueryWrapper<InventoryRecord> inventoryQueryWrapper = new QueryWrapper<>();
        inventoryQueryWrapper.eq("project_id", id);
        // 只统计出库记录
        inventoryQueryWrapper.eq("type", "consume");
        inventoryQueryWrapper.eq("is_deleted", 0);

        // 总消耗数量
        BigDecimal totalConsumption = BigDecimal.ZERO;
        List<InventoryRecord> consumptionRecords = inventoryRecordService.list(inventoryQueryWrapper);
        for (InventoryRecord record : consumptionRecords) {
            totalConsumption = totalConsumption.add(record.getQuantity());
        }

        // 构造返回数据
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalApplications", totalApplications);
        statistics.put("pendingApplications", pendingApplications);
        statistics.put("approvedApplications", approvedApplications);
        statistics.put("totalConsumption", totalConsumption.intValue());

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", statistics);

        return response;
    }

    /**
     * 添加项目
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Project project) {
        boolean result = projectService.save(project);

        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("code", 200);
            response.put("msg", "添加成功");
        } else {
            response.put("code", 500);
            response.put("msg", "添加失败");
        }

        return response;
    }

    /**
     * 更新项目
     */
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody Project project) {
        boolean result = projectService.updateById(project);

        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("code", 200);
            response.put("msg", "更新成功");
        } else {
            response.put("code", 500);
            response.put("msg", "更新失败");
        }

        return response;
    }

    /**
     * 删除项目
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        boolean result = projectService.removeById(id);

        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("code", 200);
            response.put("msg", "删除成功");
        } else {
            response.put("code", 500);
            response.put("msg", "删除失败");
        }

        return response;
    }
}
