package com.easy.monitor.service.impl;

import com.easy.monitor.mapper.ConfigMapper;
import com.easy.monitor.service.ConfigService;
import org.springframework.stereotype.Service;

@Service
public class ConfigServiceImpl implements ConfigService {

    private final ConfigMapper configMapper;

    public ConfigServiceImpl(ConfigMapper configMapper){
        this.configMapper = configMapper;
    }

    @Override
    public int getSlowThreshold() {
        String value = configMapper.getValueByKey("slow_threshold_ms");
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 1000; // 默认1秒
        }
    }

    @Override
    public void updateSlowThreshold(int threshold) {
        configMapper.updateValueByKey("slow_threshold_ms", String.valueOf(threshold));
    }
}
