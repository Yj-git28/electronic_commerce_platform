package com.ch.ch11.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台管理员实体，对应表 admintable
 */
@Data
public class Admin {
    private Integer aid;              // 管理员编号
    private String username;          // 登录账号
    private String password;          // 登录密码（MD5）
    private String realname;          // 姓名
    private LocalDateTime createdate; // 创建时间
}
