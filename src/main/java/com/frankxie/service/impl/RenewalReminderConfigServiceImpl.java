package com.frankxie.service.impl;

import com.frankxie.mapper.RenewalReminderConfigMapper;
import com.frankxie.pojo.RenewalReminderConfig;
import com.frankxie.service.RenewalReminderConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RenewalReminderConfigServiceImpl implements RenewalReminderConfigService {

    @Autowired
    private RenewalReminderConfigMapper mapper;

    @Override
    public List<RenewalReminderConfig> findAll() {
        return mapper.findAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdate(List<RenewalReminderConfig> configs) {
        if (configs == null || configs.isEmpty()) {
            return false;
        }
        int success = 0;
        for (RenewalReminderConfig c : configs) {
            if (c.getConfigId() == null) continue;
            success += mapper.update(c);
        }
        return success > 0;
    }
}
