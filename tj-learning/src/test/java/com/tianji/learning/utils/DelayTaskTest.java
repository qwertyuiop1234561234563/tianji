package com.tianji.learning.utils;


import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.DelayQueue;

@Slf4j
public class DelayTaskTest {
    @Test
    public void testDelayQueue() throws InterruptedException {
        DelayQueue<DelayTask<String>> delayQueue = new DelayQueue<>();
        log.info("开始初始化延迟任务");
        delayQueue.add(new DelayTask<>("1", Duration.ofSeconds(5)));
        delayQueue.add(new DelayTask<>("2", Duration.ofSeconds(2)));
        delayQueue.add(new DelayTask<>("3", Duration.ofSeconds(3)));
        while(true){
            DelayTask<String> delayTask = delayQueue.take();
            log.info("取出任务{}", delayTask.getData());
        }
    }
}
