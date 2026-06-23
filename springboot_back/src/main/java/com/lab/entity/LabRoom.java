package com.lab.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LabRoom {
    private Long id;
    private String roomName;
    private String location;
    private Integer capacity;
    private Long managerId;
    private Integer status;     // 0-关闭，1-开放
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联字段
    private String managerName;
}
