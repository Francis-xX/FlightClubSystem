package com.frankxie.service;

import com.frankxie.pojo.Settings;

/**
 * 系统设置服务接口
 * 提供全局配置的读取和保存功能
 */
public interface SettingsService {
    /** 获取当前系统设置 */
    Settings getSettings();

    /** 保存系统设置 */
    void saveSettings(Settings settings);
}
