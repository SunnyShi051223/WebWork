package com.lab.service;

import com.lab.entity.EquipMaintenance;
import java.util.List;

public interface EquipMaintenanceService {

    /**
     * 提交报修
     */
    void report(EquipMaintenance maintenance);

    /**
     * 处理报修（更新状态和维修说明）
     */
    void process(Long id, Integer status, String repairDesc);

    /**
     * 多条件查询报修记录
     */
    List<EquipMaintenance> search(Long equipId, Long reporterId, Integer status);

    /**
     * 获取报修详情
     */
    EquipMaintenance getById(Long id);
}
