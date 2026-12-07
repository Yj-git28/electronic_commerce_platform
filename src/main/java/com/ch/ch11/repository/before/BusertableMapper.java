package com.ch.ch11.repository.before;

import com.ch.ch11.entity.Busertable;
import org.apache.ibatis.annotations.Param;

import java.util.List;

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

    /* ---------------- 后台管理 ---------------- */

    /** 后台分页查询用户（按邮箱/昵称/电话模糊匹配） */
    List<Busertable> findAdminPage(@Param("keyword") String keyword,
                                   @Param("offset") int offset,
                                   @Param("size") int size);

    /** 后台统计用户数 */
    int countAdmin(@Param("keyword") String keyword);

    /** 修改用户账号状态（1正常 0禁用） */
    int updateStatus(@Param("bid") Integer bid, @Param("bstatus") Integer bstatus);

    /** 删除用户 */
    int deleteById(Integer bid);
}
