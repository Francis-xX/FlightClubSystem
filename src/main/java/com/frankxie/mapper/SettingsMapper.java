package com.frankxie.mapper;

import com.frankxie.pojo.Settings;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统设置 Mapper 接口
 * 负责全局配置项的增查改操作，系统初始化时会检查是否已有配置记录
 */
@Mapper
public interface SettingsMapper {
    /** 根据ID查询设置 */
    Settings selectById(Integer id);

    /** 初始化时插入默认设置 */
    void insert(Settings settings);

    /** 更新系统设置 */
    void updateById(Settings settings);
}
