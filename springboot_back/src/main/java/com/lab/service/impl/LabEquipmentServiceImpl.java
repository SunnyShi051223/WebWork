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
    public List<LabEquipment> search(String equipName, String typeCode, Long roomId, Integer status) {
        return equipmentMapper.searchWithType(equipName, typeCode, roomId, status);
    }

    @Override
    public LabEquipment getById(Long id) {
        return equipmentMapper.findById(id);
    }

    @Override
    public List<LabEquipment> getByTypeId(Long typeId) {
        return equipmentMapper.findByTypeId(typeId);
    }

    @Override
    @Transactional
    public void addInstancesForType(Long typeId, int count) {
        if (count <= 0 || count > 100) {
            throw new RuntimeException("添加数量必须在1-100之间");
        }

        Integer maxInstanceNo = equipmentMapper.findMaxInstanceNo(typeId);
        if (maxInstanceNo == null) {
            maxInstanceNo = 0;
        }

        List<LabEquipment> equipmentList = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            LabEquipment equip = new LabEquipment();
            equip.setTypeId(typeId);
            equip.setInstanceNo(maxInstanceNo + i);
            equip.setStatus(0);
            equipmentList.add(equip);
        }

        equipmentMapper.batchInsert(equipmentList);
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

