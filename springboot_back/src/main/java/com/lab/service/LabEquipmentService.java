package com.lab.service;

import com.lab.entity.LabEquipment;
import java.util.List;
import java.util.Map;

public interface LabEquipmentService {

    /**
     * 搜索设备实例
     */
    List<LabEquipment> search(String equipName, String typeCode, Long roomId, Integer status);

    /**
     * 根据ID查询设备实例
     */
    LabEquipment getById(Long id);

    /**
     * 查询某个种类的所有实例
     */
    List<LabEquipment> getByTypeId(Long typeId);

    /**
     * 为某个种类批量添加实例
     */
    void addInstancesForType(Long typeId, int count);

    /**
     * 更新设备实例状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 删除设备实例
     */
    void delete(Long id);

    List<Map<String, Object>> statisticsByRoom(String startTime, String endTime);

    List<Map<String, Object>> statisticsUsageHours(String month);

    List<Map<String, Object>> statisticsRoomUsageHours(String month);
}

