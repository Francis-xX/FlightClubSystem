package com.frankxie.mapper;

import com.frankxie.pojo.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 管理员用户 Mapper 接口
 * 处理管理员账号的登录验证、信息查询和密码修改等数据库操作
 */
@Mapper
public interface AdminUserMapper {
    /** 根据ID查询管理员 */
    AdminUser selectById(Integer id);
    
    /** 根据用户名查询管理员（用于登录验证） */
    AdminUser selectByUsername(String username);
    
    /** 更新管理员信息 */
    void updateById(AdminUser adminUser);
    
    /** 修改密码 */
    void updatePasswordByUsername(@Param("username") String username, @Param("password") String password);
}
