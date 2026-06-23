package com.lab.controller;

import com.lab.common.Result;
import com.lab.entity.LabEquipment;
import com.lab.service.LabEquipmentService;
import com.lab.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipments")
public class LabEquipmentController {

    @Autowired
    private LabEquipmentService equipmentService;

    /**
     * 查询设备列表 - 所有登录用户可访问
     */
    @GetMapping
    public Result<?> search(@RequestParam(required = false) String equipName,
                            @RequestParam(required = false) String equipNo,
                            @RequestParam(required = false) Long roomId,
                            @RequestParam(required = false) Integer status) {
        List<LabEquipment> list = equipmentService.search(equipName, equipNo, roomId, status);
        return Result.success(list);
    }

    /**
     * 查询同类型设备实例列表 - 所有登录用户可访问
     * 使用独立的顶层路径避免与 /{id} 冲突
     */

    /**
     * 查询设备详情 - 所有登录用户可访问
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        LabEquipment equipment = equipmentService.getById(id);
        if (equipment == null) {
            return Result.error("设备不存在");
        }
        return Result.success(equipment);
    }

    /**
     * 新增单个设备 - 仅管理员
     */
    @PostMapping
    public Result<?> create(@RequestBody LabEquipment equipment, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可新增设备");
        }
        equipmentService.create(equipment);
        return Result.success("创建成功", null);
    }

    /**
     * 批量新增设备实例 - 仅管理员
     */
    @PostMapping("/batch")
    public Result<?> batchCreate(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可新增设备");
        }

        Long roomId = Long.valueOf(params.get("roomId").toString());
        String equipName = params.get("equipName").toString();
        String baseNo = params.get("baseNo").toString();
        String brand = params.get("brand") != null ? params.get("brand").toString() : "";
        String model = params.get("model") != null ? params.get("model").toString() : "";
        int count = Integer.parseInt(params.get("count").toString());

        LabEquipment baseEquipment = new LabEquipment();
        baseEquipment.setRoomId(roomId);
        baseEquipment.setEquipName(equipName);
        baseEquipment.setBaseNo(baseNo);
        baseEquipment.setBrand(brand);
        baseEquipment.setModel(model);

        equipmentService.batchCreate(baseEquipment, count);
        return Result.success("批量创建成功，共创建 " + count + " 个设备实例", null);
    }

    /**
     * 编辑设备 - 仅管理员
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody LabEquipment equipment, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可编辑设备");
        }
        equipment.setId(id);
        equipmentService.update(equipment);
        return Result.success("更新成功", null);
    }

    /**
     * 更新设备状态 - 仅管理员
     */
    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam Integer status, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可更新设备状态");
        }
        equipmentService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }

    /**
     * 删除设备 - 仅管理员
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可删除设备");
        }
        equipmentService.delete(id);
        return Result.success("删除成功", null);
    }

    /**
     * 实验室设备统计 - 管理员和教师可访问
     */
    @GetMapping("/statistics/rooms")
    public Result<?> statisticsByRoom(@RequestParam(required = false) String startTime,
                                       @RequestParam(required = false) String endTime,
                                       HttpServletRequest request) {
        if (!AuthUtil.isAdminOrTeacher(request)) {
            return Result.error(403, "无权限操作，仅管理员和教师可查看统计");
        }
        List<Map<String, Object>> stats = equipmentService.statisticsByRoom(startTime, endTime);
        return Result.success(stats);
    }

    /**
     * 设备使用率统计 - 管理员和教师可访问
     */
    @GetMapping("/statistics/usage")
    public Result<?> statisticsUsage(@RequestParam(required = false) String month,
                                      HttpServletRequest request) {
        if (!AuthUtil.isAdminOrTeacher(request)) {
            return Result.error(403, "无权限操作，仅管理员和教师可查看统计");
        }
        List<Map<String, Object>> stats = equipmentService.statisticsUsageHours(month);
        return Result.success(stats);
    }

    /**
     * 实验室月度使用时长统计 - 管理员和教师可访问
     */
    @GetMapping("/statistics/room-usage")
    public Result<?> statisticsRoomUsage(@RequestParam(required = false) String month,
                                          HttpServletRequest request) {
        if (!AuthUtil.isAdminOrTeacher(request)) {
            return Result.error(403, "无权限操作，仅管理员和教师可查看统计");
        }
        List<Map<String, Object>> stats = equipmentService.statisticsRoomUsageHours(month);
        return Result.success(stats);
    }
}
