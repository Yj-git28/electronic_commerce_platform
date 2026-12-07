package com.ch.ch11.service.before;

import com.ch.ch11.entity.Busertable;
import com.ch.ch11.repository.before.BusertableMapper;
import com.ch.ch11.util.MD5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 前台用户业务
 */
@Service
public class BusertableService {

    @Autowired
    private BusertableMapper busertableMapper;

    /**
     * 用户注册
     *
     * @return true 注册成功；false 邮箱已被注册
     */
    public boolean register(Busertable user) {
        if (busertableMapper.findByBemail(user.getBemail()) != null) {
            return false;
        }
        user.setBpwd(MD5Util.md5(user.getBpwd()));
        user.setBregdate(LocalDateTime.now());
        busertableMapper.insert(user);
        return true;
    }

    /**
     * 登录校验，密码按 MD5 加密后比对
     *
     * @return 登录成功返回用户对象，否则返回 null
     */
    public Busertable login(String bemail, String rawPassword) {
        Busertable user = busertableMapper.findByBemail(bemail);
        // 后台禁用的账号不允许登录前台
        if (user != null && user.getBstatus() != null && user.getBstatus() == 0) {
            return null;
        }
        if (user != null && user.getBpwd().equals(MD5Util.md5(rawPassword))) {
            return user;
        }
        return null;
    }

    public Busertable findById(Integer bid) {
        return busertableMapper.findById(bid);
    }

    /**
     * 修改个人信息（不允许在此修改邮箱和密码）
     */
    public void updateProfile(Busertable user) {
        busertableMapper.update(user);
    }

    /**
     * 修改密码
     *
     * @return true 修改成功；false 原密码错误或用户不存在
     */
    public boolean changePassword(Integer bid, String oldPassword, String newPassword) {
        Busertable user = busertableMapper.findById(bid);
        if (user == null || !user.getBpwd().equals(MD5Util.md5(oldPassword))) {
            return false;
        }
        busertableMapper.updatePassword(bid, MD5Util.md5(newPassword));
        return true;
    }
}
