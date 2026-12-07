package com.ch.ch11.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 前台用户实体，对应表 busertable
 */
@Data
public class Busertable {
    private Integer bid;          // 用户编号
    private String bemail;        // 登录邮箱
    private String bpwd;          // 登录密码（MD5）
    private String bname;         // 昵称
    private String bphone;        // 联系电话
    private String baddress;      // 默认收货地址
    private Integer bstatus;      // 账号状态：1正常 0禁用
    private LocalDateTime bregdate; // 注册时间
}
