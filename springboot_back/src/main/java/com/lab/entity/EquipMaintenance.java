package com.lab.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EquipMaintenance {
    private Long id;
    private Long equipId;
    private Long reporterId;
    private LocalDateTime reportTime;
    private String issueDesc;
    private String repairDesc;
    private Integer status;     // 0-待处理，1-维修中，2-已修复
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联字段
    private String equipName;
    private String equipNo;
    private String reporterName;
    private String roomName;
}
