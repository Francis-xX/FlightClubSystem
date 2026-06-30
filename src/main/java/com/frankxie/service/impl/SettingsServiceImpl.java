package com.frankxie.service.impl;

import com.frankxie.mapper.SettingsMapper;
import com.frankxie.pojo.Settings;
import com.frankxie.service.SettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SettingsServiceImpl implements SettingsService {

    @Autowired
    private SettingsMapper settingsMapper;

    @Override
    public Settings getSettings() {
        // 获取ID为1的设置记录（假设只有一条全局设置）
        return settingsMapper.selectById(1);
    }

    @Override
    public void saveSettings(Settings settings) {
        // 如果设置记录存在则更新，否则插入新记录
        Settings existingSettings = settingsMapper.selectById(1);
        if (existingSettings != null) {
            settings.setId(1); // 确保更新的是ID为1的记录
            settingsMapper.updateById(settings);
        } else {
            settings.setId(1); // 新记录也使用ID为1
            settingsMapper.insert(settings);
        }
    }
}

