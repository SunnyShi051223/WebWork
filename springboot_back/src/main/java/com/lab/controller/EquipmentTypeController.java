package com.lab.controller;

import com.lab.common.Result;
import com.lab.entity.LabEquipment;
import com.lab.service.LabEquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 设备类型控制器 - 处理设备类型相关的请求
 */
@RestController
@RequestMapping("/api/equipment-types")
public class EquipmentTypeController {

    @Autowired
    private LabEquipmentService equipmentService;

    /**
     * 查询同类型设备实例列表 - 所有登录用户可访问
     */
    @GetMapping("/{baseNo}/instances")
    public Result<?> getInstances(@PathVariable String baseNo) {
        List<LabEquipment> list = equipmentService.getByBaseNo(baseNo);
        return Result.success(list);
    }
}
