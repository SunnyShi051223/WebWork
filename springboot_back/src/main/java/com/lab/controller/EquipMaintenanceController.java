package com.lab.controller;

import com.lab.common.Result;
import com.lab.entity.EquipMaintenance;
import com.lab.service.EquipMaintenanceService;
import com.lab.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
public class EquipMaintenanceController {

    @Autowired
    private EquipMaintenanceService maintenanceService;

    /**
     * 提交报修 - 所有登录用户可访问
     */
    @PostMapping
    public Result<?> report(@RequestBody EquipMaintenance maintenance, HttpServletRequest request) {
        Long userId = AuthUtil.getUserId(request);
        maintenance.setReporterId(userId);
        maintenanceService.report(maintenance);
        return Result.success("报修提交成功", null);
    }

    /**
     * 处理报修 - 仅管理员
     */
    @PutMapping("/{id}/process")
    public Result<?> process(@PathVariable Long id,
                              @RequestParam Integer status,
                              @RequestParam(required = false) String repairDesc,
                              HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可处理报修");
        }
        maintenanceService.process(id, status, repairDesc);
        return Result.success("处理完成", null);
    }

    /**
     * 查询报修列表 - 管理员可查看所有，学生和教师只能查看自己的
     */
    @GetMapping
    public Result<?> search(@RequestParam(required = false) Long equipId,
                            @RequestParam(required = false) Long reporterId,
                            @RequestParam(required = false) Integer status,
                            HttpServletRequest request) {
        // 学生和教师只能查看自己的报修
        if (!AuthUtil.isAdmin(request)) {
            reporterId = AuthUtil.getUserId(request);
        }
        List<EquipMaintenance> list = maintenanceService.search(equipId, reporterId, status);
        return Result.success(list);
    }

    /**
     * 查询报修详情 - 所有登录用户可访问
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        EquipMaintenance maintenance = maintenanceService.getById(id);
        if (maintenance == null) {
            return Result.error("报修记录不存在");
        }
        return Result.success(maintenance);
    }
}
