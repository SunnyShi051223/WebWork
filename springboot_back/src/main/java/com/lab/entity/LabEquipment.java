package com.lab.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LabEquipment {
    private Long id;
    private Long roomId;
    private String equipName;
    private String equipNo;      // 完整设备编号，如 EQ-2024-001-1
    private String baseNo;       // 基础编号，如 EQ-2024-001
    private Integer instanceNo;  // 实例序号，如 1, 2, 3
    private String brand;
    private String model;
    private Integer status;      // 0-可用，1-占用，2-维修中，3-报废
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联字段
    private String roomName;
    private String location;
}
