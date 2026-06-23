package com.lab.controller;

import com.lab.common.Result;
import com.lab.entity.EquipmentType;
import com.lab.service.EquipmentTypeService;
import com.lab.service.LabEquipmentService;
import com.lab.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment-types")
public class EquipmentTypeController {

    @Autowired
    private EquipmentTypeService equipmentTypeService;

    @Autowired
    private LabEquipmentService labEquipmentService;

    /**
     * 查询实验室的所有设备种类 - 所有登录用户可访问
     */
    @GetMapping
    public Result<?> getByRoom(@RequestParam Long roomId) {
        List<EquipmentType> list = equipmentTypeService.getByRoom(roomId);
        return Result.success(list);
    }

    /**
     * 查询某个设备种类的所有实例 - 所有登录用户可访问
     */
    @GetMapping("/{typeId}/instances")
    public Result<?> getInstances(@PathVariable Long typeId) {
        return Result.success(labEquipmentService.getByTypeId(typeId));
    }

    /**
     * 创建设备种类 - 仅管理员
     */
    @PostMapping
    public Result<?> create(@RequestBody EquipmentType equipmentType, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可创建设备种类");
        }
        try {
            equipmentTypeService.create(equipmentType);
            return Result.success("创建成功", equipmentType);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    /**
     * 编辑设备种类 - 仅管理员
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody EquipmentType equipmentType, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可编辑设备种类");
        }
        equipmentType.setId(id);
        equipmentTypeService.update(equipmentType);
        return Result.success("更新成功", null);
    }

    /**
     * 删除设备种类（级联删除实例） - 仅管理员
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可删除设备种类");
        }
        equipmentTypeService.delete(id);
        return Result.success("删除成功", null);
    }

    /**
     * 为设备种类批量添加实例 - 仅管理员
     */
    @PostMapping("/{typeId}/instances")
    public Result<?> addInstances(@PathVariable Long typeId, @RequestParam Integer count, HttpServletRequest request) {
        if (!AuthUtil.isAdmin(request)) {
            return Result.error(403, "无权限操作，仅管理员可添加设备实例");
        }
        labEquipmentService.addInstancesForType(typeId, count);
        return Result.success("成功添加 " + count + " 个设备实例", null);
    }
}
