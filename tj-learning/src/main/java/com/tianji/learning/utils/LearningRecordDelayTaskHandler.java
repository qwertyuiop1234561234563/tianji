package com.tianji.learning.utils;

import com.tianji.common.utils.JsonUtils;
import com.tianji.common.utils.StringUtils;
import com.tianji.learning.domain.po.LearningLesson;
import com.tianji.learning.domain.po.LearningRecord;
import com.tianji.learning.mapper.LearningRecordMapper;
import com.tianji.learning.service.ILearningLessonService;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.DelayQueue;


@RequiredArgsConstructor
@Slf4j
@Component
public class LearningRecordDelayTaskHandler {

    private final StringRedisTemplate redisTemplate;
    private final LearningRecordMapper recordMapper;
    private final ILearningLessonService lessonService;
    private final DelayQueue<DelayTask<RecordTaskData>> delayQueue = new DelayQueue<>();
    private final static String RECORD_KEY_TEMPLATE = "learning:record:{}";
    private static volatile boolean begin = true;
    @PostConstruct
    public void init(){
        CompletableFuture.runAsync(this::handleDelayTask);
    }
    public void destroy(){
        begin = false;
                log.info("延时任务处理线程已停止");
        }


        public void addLearningRecordTask(LearningRecord record){
           writeRecordCache(record);
           delayQueue.add(new DelayTask<>(new RecordTaskData(record), Duration.ofSeconds(20)));
        }
    public void handleDelayTask(){
        while (true){
            try {
                DelayTask<RecordTaskData> task = delayQueue.take();
                RecordTaskData data = task.getData();
                //1.查询缓存
                LearningRecord record = readRecordCache(data.getLessonId(), data.getSectionId());
                //2.判断是否过期
                if(record == null){
                    log.warn("学习记录缓存已过期，lessonId：{}，sectionId：{}", data.getLessonId(), data.getSectionId());
                    continue;
                }

                if(Objects.equals(data.getMoment(), record.getMoment())){
                    continue;
                }
                record.setFinished(null);
                recordMapper.updateById(record);
                LearningLesson lesson = new LearningLesson();
                lesson.setId(data.getLessonId());
                lesson.setLatestSectionId(data.getSectionId());
                lesson.setLatestLearnTime(LocalDateTime.now());
                lessonService.updateById(lesson);
            } catch (InterruptedException e) {
                log.error("处理学习记录延时任务失败",e);
            }
        }
    }


    public void writeRecordCache(LearningRecord record) {
        log.debug("写入学习记录缓存");
        try {
            //1.数据转换
            String json = JsonUtils.toJsonStr(new RecordCache(record));
            //2，写入redis
            String key = StringUtils.format(RECORD_KEY_TEMPLATE, record.getLessonId());
            redisTemplate.opsForHash().put(key, record.getSectionId().toString(), json);
            //3，添加缓存过期时间
            redisTemplate.expire(key, Duration.ofMinutes(1));
        } catch (Exception e) {
            log.error("写入学习记录缓存失败",e);
        }
    }

    public LearningRecord readRecordCache(Long lessonId,Long sectionId){
        try {
            String key = StringUtils.format(RECORD_KEY_TEMPLATE, lessonId);
            Object cacheData =  redisTemplate.opsForHash().get(key, sectionId.toString());
            if(cacheData == null){
                return null;
            }
            return JsonUtils.toBean(cacheData.toString(), LearningRecord.class);
        } catch (Exception e) {
            log.error("读取学习记录缓存失败",e);
            return  null;
        }

    }

    public void cleanRecordCache(Long lessonId,Long sectionId){
        try {
            String key = StringUtils.format(RECORD_KEY_TEMPLATE, lessonId);
            redisTemplate.opsForHash().delete(key, sectionId.toString());
        } catch (Exception e) {
            log.error("清除学习记录缓存失败",e);
        }
    }

    @Data
    @NoArgsConstructor
    private static class RecordCache{
        private  Long id;
        private  Integer moment;
        private  Boolean finished;

        public RecordCache(LearningRecord record) {
            this.id = record.getId();
            this.moment = record.getMoment();
            this.finished = record.getFinished();
        }
    }
    @Data
    @NoArgsConstructor
    private static class RecordTaskData{
        private Long lessonId;
        private  Long sectionId;
        private Integer moment;

        public RecordTaskData(LearningRecord record) {
            this.lessonId = record.getLessonId();
            this.sectionId = record.getSectionId();
            this.moment = record.getMoment();
        }
    }
}
