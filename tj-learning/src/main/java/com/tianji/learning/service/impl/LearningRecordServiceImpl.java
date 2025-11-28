package com.tianji.learning.service.impl;

import com.tianji.api.client.course.CourseClient;
import com.tianji.api.dto.course.CourseFullInfoDTO;
import com.tianji.api.dto.leanring.LearningLessonDTO;
import com.tianji.api.dto.leanring.LearningRecordDTO;
import com.tianji.common.exceptions.DbException;
import com.tianji.common.utils.BeanUtils;
import com.tianji.common.utils.UserContext;
import com.tianji.learning.domain.dto.LearningRecordFormDTO;
import com.tianji.learning.domain.po.LearningLesson;
import com.tianji.learning.domain.po.LearningRecord;
import com.tianji.learning.enums.LessonStatus;
import com.tianji.learning.enums.SectionType;
import com.tianji.learning.mapper.LearningRecordMapper;
import com.tianji.learning.service.ILearningLessonService;
import com.tianji.learning.service.ILearningRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * 学习记录表 服务实现类
 * </p>
 *
 * @author foryou
 * @since 2025-11-28
 */
@Service
@RequiredArgsConstructor
public class LearningRecordServiceImpl extends ServiceImpl<LearningRecordMapper, LearningRecord> implements ILearningRecordService {

    private final ILearningLessonService lessonService;
    private final CourseClient courseClient;

    @Override
    public LearningLessonDTO queryLearningRecordByCourseId(Long courseId) {
        Long userId = UserContext.getUser();
        LearningLesson lesson = lessonService.queryByUserIdAndCourseId(userId, courseId);
        if(lesson == null){
            return null;
        }
        List<LearningRecord> records = lambdaQuery()
                .eq(LearningRecord::getLessonId, lesson.getId())
                .list();
        List<LearningRecordDTO> learningRecordDTOS = BeanUtils.copyList(records, LearningRecordDTO.class);
        LearningLessonDTO dto = new LearningLessonDTO();
        dto.setId(lesson.getId());
        dto.setLatestSectionId(lesson.getLatestSectionId());
        dto.setRecords(learningRecordDTOS);
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addLearningRecord(LearningRecordFormDTO formDTO) {
        Long  userId = UserContext.getUser();
        boolean finished = false;
        if (formDTO.getSectionType() == SectionType.VIDEO) {
            finished = handleVideoRecord(userId,formDTO);
        }else {
            finished = handleExamRecord(userId,formDTO);
        }

        handleLearningLessonChanges(formDTO,finished);
    }

    private void handleLearningLessonChanges(LearningRecordFormDTO formDTO, boolean finished) {
        LearningLesson lesson = lessonService.getById(formDTO.getLessonId());
        if(lesson == null){
            throw new DbException("课程不存在！");
        }
        boolean allLearned = false;
        if (finished){
            CourseFullInfoDTO cInfo = courseClient.getCourseInfoById(lesson.getCourseId(), false, false);
            if (cInfo == null){
                throw new DbException("课程不存在！");
            }
             allLearned = lesson.getLearnedSections() + 1>=cInfo.getSectionNum();
        }
        lessonService.lambdaUpdate()
                .set(lesson.getLearnedSections()==0, LearningLesson::getStatus, LessonStatus.LEARNING.getValue())
                .set(allLearned, LearningLesson::getStatus, LessonStatus.FINISHED.getValue())
                .set(!finished, LearningLesson::getLatestSectionId, formDTO.getSectionId())
                .set(!finished, LearningLesson::getLatestLearnTime, formDTO.getCommitTime())
                .setSql(finished,"learned_sections = learned_sections + 1")
                .eq(LearningLesson::getId, lesson.getId())
                .update();
    }
    private boolean handleExamRecord(Long userId, LearningRecordFormDTO formDTO) {
        LearningRecord record = BeanUtils.copyBean(formDTO, LearningRecord.class);
        record.setUserId(userId);
        record.setFinished(true);
        record.setFinishTime(formDTO.getCommitTime());
        // 3.1.添加学习记录
        boolean save = save(record);
        if(!save){
            throw new DbException("添加学习记录失败！");
        }
        return true;
    }
    private boolean handleVideoRecord(Long userId, LearningRecordFormDTO formDTO) {
        LearningRecord old = lambdaQuery().eq(LearningRecord::getLessonId, formDTO.getLessonId())
                .eq(LearningRecord::getSectionId, formDTO.getSectionId())
                .one();
        if(old == null){
            LearningRecord record = BeanUtils.copyBean(formDTO, LearningRecord.class);
            record.setUserId(userId);
            boolean save = save(record);
            if(!save){
                throw new DbException("添加学习记录失败！");
            }
            return false;
        }

        boolean finished = !old.getFinished() && formDTO.getMoment() * 2 >= formDTO.getDuration();
        boolean update = lambdaUpdate()
                .set(LearningRecord::getMoment, formDTO.getMoment())
                .set(finished, LearningRecord::getFinished, true)
                .set(finished, LearningRecord::getFinishTime, formDTO.getCommitTime())
                .eq(LearningRecord::getId, old.getId())
                .update();
        if(!update){
            throw new DbException("更新学习记录失败！");
        }
        return finished;
    }
}
