package com.lab.service;

import com.lab.entity.LabEquipment;
import java.util.List;
import java.util.Map;

public interface LabEquipmentService {

    List<LabEquipment> search(String equipName, String equipNo, Long roomId, Integer status);

    LabEquipment getById(Long id);

    /**
     * 创建单个设备
     */
    void create(LabEquipment equipment);

    /**
     * 批量创建设备实例
     * @param baseEquipment 基础设备信息
     * @param count 创建数量
     */
    void batchCreate(LabEquipment baseEquipment, int count);

    /**
     * 查询同类型的设备实例列表
     */
    List<LabEquipment> getByBaseNo(String baseNo);

    void update(LabEquipment equipment);

    void updateStatus(Long id, Integer status);

    void delete(Long id);

    List<Map<String, Object>> statisticsByRoom(String startTime, String endTime);

    List<Map<String, Object>> statisticsUsageHours(String month);

    List<Map<String, Object>> statisticsRoomUsageHours(String month);
}
