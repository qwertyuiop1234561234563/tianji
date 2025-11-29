package com.tianji.learning.utils;

import lombok.Data;

import java.time.Duration;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;


@Data
public class DelayTask<T> implements Delayed {

    private T data;
    private Long deadlineNanos;

    public DelayTask(T data, Duration delay) {
        this.data = data;
        this.deadlineNanos = System.nanoTime() + delay.toNanos();
    }
    @Override
    public long getDelay(TimeUnit unit) {
        return unit.convert(Math.max(0, deadlineNanos - System.nanoTime()), TimeUnit.NANOSECONDS);
    }

    @Override
    public int compareTo(Delayed o) {
        long l = getDelay(TimeUnit.NANOSECONDS) - o.getDelay(TimeUnit.NANOSECONDS);
        return Long.compare(l, 0);
    }
}
