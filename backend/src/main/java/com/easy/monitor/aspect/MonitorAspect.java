package com.easy.monitor.aspect;

import com.easy.monitor.entity.SlowLog;
import com.easy.monitor.mapper.SlowLogMapper;
import com.easy.monitor.service.ConfigService;
import com.easy.monitor.util.RedisUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Aspect
@Component
public class MonitorAspect {

    private final SlowLogMapper slowLogMapper;
    private final RedisUtil redisUtil;
    private final ConfigService configService;

    private static final int QPS_THRESHOLD = 30;
    private static final int WINDOW_SECONDS = 1;

    private final AtomicLong lastQpsAlertTime = new AtomicLong(0);
    private static final long QPS_ALERT_INTERVAL = 60000;

    public MonitorAspect(SlowLogMapper slowLogMapper, RedisUtil redisUtil, ConfigService configService) {
        this.slowLogMapper = slowLogMapper;
        this.redisUtil = redisUtil;
        this.configService = configService;
    }

    @Around("execution(* com.easy.monitor.controller..*.*(..))")
    public Object monitor(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        int threshold = configService.getSlowThreshold();

        String path = "";
        String method = "";

        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                path = request.getRequestURI();
                method = request.getMethod();
            }

            redisUtil.recordGlobalRequest();

            String qpsKey = "qps:" + path + ":" + method;
            long currentQps = redisUtil.incrementAndGetCount(qpsKey, WINDOW_SECONDS);

            if (currentQps > QPS_THRESHOLD) {
                long now = System.currentTimeMillis();
                if (now - lastQpsAlertTime.get() > QPS_ALERT_INTERVAL) {
                    if (lastQpsAlertTime.compareAndSet(lastQpsAlertTime.get(), now)) {
                        log.warn("QPS 告警 | {} {} | 当前QPS: {} | 阈值: {}", method, path, currentQps, QPS_THRESHOLD);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("监控前置逻辑异常，不影响业务执行: {}", e.getMessage());
        }

        Object result = joinPoint.proceed();

        long duration = System.currentTimeMillis() - start;
        if (duration > threshold) {
            log.warn("慢接口告警 | {} {} | 耗时: {} ms | 阈值: {} ms", method, path, duration, threshold);
            saveSlowLogAsync(path, method, (int) duration, threshold);
        }

        return result;
    }

    @Async
    public void saveSlowLogAsync(String path, String method, int duration, int threshold) {
        try {
            SlowLog logEntity = new SlowLog();
            logEntity.setPath(path);
            logEntity.setMethod(method);
            logEntity.setDuration(duration);
            logEntity.setThreshold(threshold);
            slowLogMapper.insert(logEntity);
            log.debug("慢日志已异步保存 | {} {} | 耗时: {} ms", method, path, duration);
        } catch (Exception e) {
            log.error("慢日志异步保存失败 | {} {} | 错误: {}", method, path, e.getMessage());
        }
    }
}
