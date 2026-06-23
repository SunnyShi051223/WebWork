package com.lab.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentType {
    private Long id;
    private Long roomId;
    private String typeCode;      // 设备种类编号，如 A、B、C...Z、AA、AB...
    private String equipName;
    private String brand;
    private String model;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联字段
    private String roomName;
    private List<LabEquipment> instances;  // 该种类的所有实例
}
