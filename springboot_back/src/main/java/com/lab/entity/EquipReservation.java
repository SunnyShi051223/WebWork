package com.lab.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EquipReservation {
    private Long id;
    private Long userId;
    private Long equipId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String purpose;
    private Integer status;         // 0-待审核，1-预约成功，2-已取消，3-已完成，4-超时违约
    private LocalDateTime checkinTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联字段
    private String userName;
    private String realName;
    private String equipName;
    private String equipNo;
    private String roomName;
}
