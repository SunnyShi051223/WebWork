package com.lab.service.impl;

import com.lab.entity.LabEquipment;
import com.lab.mapper.LabEquipmentMapper;
import com.lab.service.LabEquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LabEquipmentServiceImpl implements LabEquipmentService {

    @Autowired
    private LabEquipmentMapper equipmentMapper;

    @Override
    public List<LabEquipment> search(String equipName, String equipNo, Long roomId, Integer status) {
        return equipmentMapper.searchWithRoom(equipName, equipNo, roomId, status);
    }

    @Override
    public LabEquipment getById(Long id) {
        return equipmentMapper.findById(id);
    }

    @Override
    public void create(LabEquipment equipment) {
        LabEquipment existing = equipmentMapper.findByEquipNo(equipment.getEquipNo());
        if (existing != null) {
            throw new RuntimeException("设备编号已存在");
        }
        // 如果没有设置baseNo，则默认为equipNo
        if (equipment.getBaseNo() == null || equipment.getBaseNo().isEmpty()) {
            equipment.setBaseNo(equipment.getEquipNo());
        }
        if (equipment.getInstanceNo() == null) {
            equipment.setInstanceNo(1);
        }
        equipmentMapper.insert(equipment);
    }

    @Override
    @Transactional
    public void batchCreate(LabEquipment baseEquipment, int count) {
        if (count <= 0 || count > 100) {
            throw new RuntimeException("创建数量必须在1-100之间");
        }

        // 获取当前基础编号的最大实例序号
        Integer maxInstanceNo = equipmentMapper.findMaxInstanceNo(baseEquipment.getBaseNo());
        if (maxInstanceNo == null) {
            maxInstanceNo = 0;
        }

        // 批量创建设备实例
        List<LabEquipment> equipmentList = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            LabEquipment equip = new LabEquipment();
            equip.setRoomId(baseEquipment.getRoomId());
            equip.setEquipName(baseEquipment.getEquipName());
            equip.setBaseNo(baseEquipment.getBaseNo());
            equip.setInstanceNo(maxInstanceNo + i);
            equip.setEquipNo(baseEquipment.getBaseNo() + "-" + (maxInstanceNo + i));
            equip.setBrand(baseEquipment.getBrand());
            equip.setModel(baseEquipment.getModel());
            equip.setStatus(0); // 默认可用
            equipmentList.add(equip);
        }

        equipmentMapper.batchInsert(equipmentList);
    }

    @Override
    public List<LabEquipment> getByBaseNo(String baseNo) {
        return equipmentMapper.findByBaseNo(baseNo);
    }

    @Override
    public void update(LabEquipment equipment) {
        equipmentMapper.update(equipment);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        equipmentMapper.updateStatus(id, status);
    }

    @Override
    public void delete(Long id) {
        equipmentMapper.deleteById(id);
    }

    @Override
    public List<Map<String, Object>> statisticsByRoom(String startTime, String endTime) {
        return equipmentMapper.statisticsByRoom(startTime, endTime);
    }

    @Override
    public List<Map<String, Object>> statisticsUsageHours(String month) {
        return equipmentMapper.statisticsUsageHours(month);
    }

    @Override
    public List<Map<String, Object>> statisticsRoomUsageHours(String month) {
        return equipmentMapper.statisticsRoomUsageHours(month);
    }
}
