package com.easy.monitor.service;

import com.easy.monitor.dto.MonitorStatsVO;
import com.easy.monitor.dto.QpsPointVO;
import com.easy.monitor.entity.SlowLog;
import com.easy.monitor.mapper.SlowLogMapper;
import com.easy.monitor.util.RedisUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class MonitorService {

    private static final DateTimeFormatter TIME_LABEL = DateTimeFormatter.ofPattern("HH:mm");
    private static final int MAX_SLOW_LOG_LIMIT = 200;

    private final SlowLogMapper slowLogMapper;
    private final RedisUtil redisUtil;

    public MonitorService(SlowLogMapper slowLogMapper, RedisUtil redisUtil) {
        this.slowLogMapper = slowLogMapper;
        this.redisUtil = redisUtil;
    }

    public MonitorStatsVO getStats() {
        long totalRequests = redisUtil.getTotalRequests();
        long slowCount = slowLogMapper.countAll();
        double avgDuration = slowLogMapper.avgDuration();
        long todaySlowCount = slowLogMapper.countSince(LocalDate.now().atStartOfDay());
        return MonitorStatsVO.builder()
                .totalRequests(totalRequests)
                .avgDuration(Math.round(avgDuration * 100.0) / 100.0)
                .slowCount(slowCount)
                .todaySlowCount(todaySlowCount)
                .build();
    }

    public List<QpsPointVO> getQpsTrend(int minutes) {
        int window = Math.min(Math.max(minutes, 1), 120);
        DateTimeFormatter fullFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return redisUtil.getQpsTrend(window).stream()
                .map(point -> new QpsPointVO(
                        LocalDateTime.parse(point.get("time"), fullFormat).format(TIME_LABEL),
                        Long.parseLong(point.get("count"))))
                .toList();
    }

    public List<SlowLog> listSlowLogs(String path, LocalDateTime startTime, LocalDateTime endTime, Integer limit) {
        int size = limit == null ? 50 : Math.min(Math.max(limit, 1), MAX_SLOW_LOG_LIMIT);
        return slowLogMapper.findByCondition(path, startTime, endTime, size);
    }
}
