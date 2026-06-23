package com.lab.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SysUser {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private Integer role;       // 0-学生，1-教师，2-管理员
    private Integer status;     // 0-禁用，1-正常
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
