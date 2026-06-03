package com.easy.monitor.util;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {

    private static final String SLIDING_WINDOW_LUA_SCRIPT =
            "local key = KEYS[1]\n" +
            "local now = tonumber(ARGV[1])\n" +
            "local windowStart = tonumber(ARGV[2])\n" +
            "local windowSeconds = tonumber(ARGV[3])\n" +
            "redis.call('ZADD', key, now, tostring(now))\n" +
            "redis.call('ZREMRANGEBYSCORE', key, 0, windowStart)\n" +
            "redis.call('EXPIRE', key, windowSeconds + 1)\n" +
            "return redis.call('ZCARD', key)";

    private static final String KEY_TOTAL_REQUESTS = "monitor:stats:total_requests";
    private static final String KEY_QPS_MINUTE_PREFIX = "monitor:qps:minute:";
    private static final DateTimeFormatter MINUTE_KEY_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmm");

    private final StringRedisTemplate redisTemplate;
    private final DefaultRedisScript<Long> slidingWindowScript;

    public RedisUtil(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.slidingWindowScript = new DefaultRedisScript<>();
        this.slidingWindowScript.setScriptText(SLIDING_WINDOW_LUA_SCRIPT);
        this.slidingWindowScript.setResultType(Long.class);
    }

    public long incrementAndGetCount(String key, int windowSeconds) {
        long now = System.currentTimeMillis();
        long windowStart = now - windowSeconds * 1000L;
        Long count = redisTemplate.execute(
                slidingWindowScript,
                Arrays.asList(key),
                String.valueOf(now),
                String.valueOf(windowStart),
                String.valueOf(windowSeconds)
        );
        return count == null ? 0L : count;
    }

    public void recordGlobalRequest() {
        redisTemplate.opsForValue().increment(KEY_TOTAL_REQUESTS);
        String minuteKey = KEY_QPS_MINUTE_PREFIX + LocalDateTime.now().format(MINUTE_KEY_FORMAT);
        redisTemplate.opsForValue().increment(minuteKey);
        redisTemplate.expire(minuteKey, 2, TimeUnit.HOURS);
    }

    public long getTotalRequests() {
        String value = redisTemplate.opsForValue().get(KEY_TOTAL_REQUESTS);
        return value == null ? 0L : Long.parseLong(value);
    }

    public List<Map<String, String>> getQpsTrend(int minutes) {
        List<Map<String, String>> points = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        for (int i = minutes - 1; i >= 0; i--) {
            LocalDateTime pointTime = now.minusMinutes(i);
            String redisKey = KEY_QPS_MINUTE_PREFIX + pointTime.format(MINUTE_KEY_FORMAT);
            String count = redisTemplate.opsForValue().get(redisKey);
            Map<String, String> point = new LinkedHashMap<>();
            point.put("time", pointTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            point.put("count", count == null ? "0" : count);
            points.add(point);
        }
        return points;
    }
}
