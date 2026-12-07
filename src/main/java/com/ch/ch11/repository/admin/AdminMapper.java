package com.ch.ch11.repository.admin;

import com.ch.ch11.entity.Admin;

/**
 * 后台管理员 Mapper
 */
public interface AdminMapper {

    /** 根据登录账号查询管理员 */
    Admin findByUsername(String username);
}
