package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bamboohub.entity.Supplier;
import com.bamboohub.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 供应商控制器
 * 提供供应商信息管理的REST API接口
 *
 * @author bamboohub
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/supplier")
public class SupplierController {
    
    @Autowired
    private SupplierService supplierService;
    
    /**
     * 分页查询供应商列表
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer limit,
                                   @RequestParam(required = false) String name,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) String startDate,
                                   @RequestParam(required = false) String endDate) {
        Page<Supplier> pageParam = new Page<>(page, limit);
        QueryWrapper<Supplier> queryWrapper = new QueryWrapper<>();
        
        // 优先使用 keyword 参数，兼容 name 参数
        String searchKeyword = (keyword != null && !keyword.isEmpty()) ? keyword : name;
        
        if (searchKeyword != null && !searchKeyword.isEmpty()) {
            // 支持多字段搜索：供应商名称、联系人、电话
            queryWrapper.and(qw -> {
                qw.like("name", searchKeyword)
                  .or()
                  .like("contact_person", searchKeyword)
                  .or()
                  .like("phone", searchKeyword);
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
        
        Page<Supplier> result = supplierService.page(pageParam, queryWrapper);
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", result.getRecords());
        response.put("count", result.getTotal());
        
        return response;
    }
    
    /**
     * 根据ID获取供应商详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Supplier supplier = supplierService.getById(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", supplier);
        
        return response;
    }
    
    /**
     * 添加供应商
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Supplier supplier) {
        boolean result = supplierService.save(supplier);
        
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
     * 更新供应商
     */
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody Supplier supplier) {
        boolean result = supplierService.updateById(supplier);
        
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
     * 删除供应商
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        boolean result = supplierService.removeById(id);
        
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



