package com.easy.monitor.service;

public interface ConfigService {
    int getSlowThreshold();
    void updateSlowThreshold(int threshold);
}
