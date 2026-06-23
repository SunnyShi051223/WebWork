package com.lab.service.impl;

import com.lab.entity.EquipMaintenance;
import com.lab.entity.LabEquipment;
import com.lab.mapper.EquipMaintenanceMapper;
import com.lab.mapper.LabEquipmentMapper;
import com.lab.service.EquipMaintenanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipMaintenanceServiceImpl implements EquipMaintenanceService {

    @Autowired
    private EquipMaintenanceMapper maintenanceMapper;

    @Autowired
    private LabEquipmentMapper equipmentMapper;

    @Override
    @Transactional
    public void report(EquipMaintenance maintenance) {
        // 校验设备是否存在
        LabEquipment equipment = equipmentMapper.findById(maintenance.getEquipId());
        if (equipment == null) {
            throw new RuntimeException("设备不存在");
        }

        // 创建报修记录
        maintenance.setStatus(0);
        maintenanceMapper.insert(maintenance);

        // 联动变更设备状态为维修中
        equipmentMapper.updateStatus(maintenance.getEquipId(), 2);
    }

    @Override
    @Transactional
    public void process(Long id, Integer status, String repairDesc) {
        EquipMaintenance maintenance = maintenanceMapper.findById(id);
        if (maintenance == null) {
            throw new RuntimeException("报修记录不存在");
        }

        maintenanceMapper.updateStatus(id, status, repairDesc);

        // 如果已修复，恢复设备状态为可用
        if (status == 2) {
            equipmentMapper.updateStatus(maintenance.getEquipId(), 0);
        }
    }

    @Override
    public List<EquipMaintenance> search(Long equipId, Long reporterId, Integer status) {
        return maintenanceMapper.searchWithDetail(equipId, reporterId, status);
    }

    @Override
    public EquipMaintenance getById(Long id) {
        return maintenanceMapper.findById(id);
    }
}
