package com.frankxie.service;

import com.frankxie.pojo.Admin;

/**
 * 管理员服务接口
 * 提供管理员登录验证功能
 */
public interface AdminService {

    /** 管理员登录验证，验证账号密码是否匹配 */
    Admin adminLogin(Admin admin);

}
