package com.lab.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LabEquipment {
    private Long id;
    private Long typeId;
    private Integer instanceNo;
    private Integer status;      // 0-可用，1-占用，2-维修中，3-报废
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联字段（用于展示）
    private String equipName;
    private String typeCode;
    private String roomName;
}

