package com.tianji.promotion.utils;

import com.tianji.common.utils.BooleanUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class RedisLock {

    private final StringRedisTemplate redisTemplate;
    private final String key;
    public boolean tryLock(long leaseTime , TimeUnit unit) {
        String value = Thread.currentThread().getName();
        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, value, leaseTime, unit);
        return BooleanUtils.isTrue(success);
    }
    public void unlock() {
        redisTemplate.delete(key);
    }
}
