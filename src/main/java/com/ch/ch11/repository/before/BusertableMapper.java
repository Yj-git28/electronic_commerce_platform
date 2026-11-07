package com.ch.ch11.repository.before;

import com.ch.ch11.entity.Busertable;
import org.apache.ibatis.annotations.Param;

/**
 * 前台用户 Mapper
 */
public interface BusertableMapper {

    /** 根据邮箱查询用户（登录、注册查重使用） */
    Busertable findByBemail(String bemail);

    /** 根据编号查询用户 */
    Busertable findById(Integer bid);

    /** 新增用户（注册） */
    int insert(Busertable user);

    /** 修改个人信息 */
    int update(Busertable user);

    /** 修改密码 */
    int updatePassword(@Param("bid") Integer bid, @Param("bpwd") String bpwd);
}
