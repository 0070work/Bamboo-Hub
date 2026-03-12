package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bamboohub.entity.Project;
import com.bamboohub.entity.MaterialApplication;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.service.ProjectService;
import com.bamboohub.service.MaterialApplicationService;
import com.bamboohub.service.InventoryRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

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
