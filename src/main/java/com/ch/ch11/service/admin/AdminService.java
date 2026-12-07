package com.ch.ch11.service.admin;

import com.ch.ch11.entity.Admin;
import com.ch.ch11.repository.admin.AdminMapper;
import com.ch.ch11.util.MD5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 后台管理员业务
 */
@Service
public class AdminService {

    @Autowired
    private AdminMapper adminMapper;

    /**
     * 管理员登录校验，密码按 MD5 加密后与数据库比对
     *
     * @return 登录成功返回管理员对象，否则返回 null
     */
    public Admin login(String username, String rawPassword) {
        Admin admin = adminMapper.findByUsername(username);
        if (admin != null && admin.getPassword().equals(MD5Util.md5(rawPassword))) {
            return admin;
        }
        return null;
    }
}
