package com.tianji.learning.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianji.api.cache.CategoryCache;
import com.tianji.api.client.course.CatalogueClient;
import com.tianji.api.client.course.CategoryClient;
import com.tianji.api.client.course.CourseClient;
import com.tianji.api.client.search.SearchClient;
import com.tianji.api.client.user.UserClient;
import com.tianji.api.dto.course.CataSimpleInfoDTO;
import com.tianji.api.dto.course.CourseFullInfoDTO;
import com.tianji.api.dto.course.CourseSimpleInfoDTO;
import com.tianji.api.dto.user.UserDTO;
import com.tianji.common.domain.dto.PageDTO;
import com.tianji.common.exceptions.BadRequestException;
import com.tianji.common.utils.BeanUtils;
import com.tianji.common.utils.CollUtils;
import com.tianji.common.utils.StringUtils;
import com.tianji.common.utils.UserContext;
import com.tianji.learning.domain.dto.QuestionFormDTO;
import com.tianji.learning.domain.po.InteractionQuestion;
import com.tianji.learning.domain.po.InteractionReply;
import com.tianji.learning.domain.query.QuestionAdminPageQuery;
import com.tianji.learning.domain.query.QuestionPageQuery;
import com.tianji.learning.domain.vo.QuestionAdminVO;
import com.tianji.learning.domain.vo.QuestionVO;
import com.tianji.learning.enums.QuestionStatus;
import com.tianji.learning.mapper.InteractionQuestionMapper;
import com.tianji.learning.service.IInteractionQuestionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tianji.learning.service.IInteractionReplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 互动提问的问题表 服务实现类
 * </p>
 *
 * @author foryou
 * @since 2025-11-29
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InteractionQuestionServiceImpl extends ServiceImpl<InteractionQuestionMapper, InteractionQuestion> implements IInteractionQuestionService {

    private final IInteractionReplyService replyService;
    private final UserClient userClient;
    private final CourseClient courseClient;
    private final SearchClient searchClient;
    private final CategoryClient categoryClient;
    private final CategoryCache categoryCache;
    private final CatalogueClient catalogueClient;

    @Override
    public void saveQuestion(QuestionFormDTO questionDTO) {
        Long userId = UserContext.getUser();
        InteractionQuestion question = BeanUtils.copyBean(questionDTO, InteractionQuestion.class);
        question.setUserId(userId);
        save(question);
    }

    @Override
    public PageDTO<QuestionVO> queryQuestionPage(QuestionPageQuery query) {
        Long courseId = query.getCourseId();
        Long sectionId = query.getSectionId();
        if(courseId == null && sectionId == null){
            throw new BadRequestException("请指定课程id或小节id");

        }
        Page<InteractionQuestion> page = lambdaQuery()
                .select(info->!info.getProperty().equals("description"))
                .eq(query.getOnlyMine(), InteractionQuestion::getUserId, UserContext.getUser())
                .eq(courseId != null, InteractionQuestion::getCourseId, courseId)
                .eq(sectionId != null, InteractionQuestion::getSectionId, sectionId)
                .eq(InteractionQuestion::getHidden, false)
                .page(query.toMpPageDefaultSortByCreateTimeDesc());
        List<InteractionQuestion> records = page.getRecords();
        if(CollUtils.isEmpty(records)){
            return PageDTO.empty(page);
        }
        Set<Long> userIds = new HashSet<>();
        Set<Long> answerIds = new HashSet<>();
        for(InteractionQuestion record : records){
            if(!record.getAnonymity()){
                userIds.add(record.getUserId());
            }
            answerIds.add(record.getLatestAnswerId());
        }
        answerIds.remove(null);
        Map<Long, InteractionReply> replyMap = new HashMap<>(answerIds.size());
        if(CollUtils.isNotEmpty(answerIds)){
            List<InteractionReply> replies = replyService.listByIds(answerIds);

            for (InteractionReply reply : replies){
                replyMap.put(reply.getId(), reply);
                if(!reply.getAnonymity()){
                    userIds.add(reply.getUserId());
                }
            }
        }
        userIds.remove(null);
        Map<Long, UserDTO> userMap = new HashMap<>(userIds.size());
        if(CollUtils.isNotEmpty(userIds)){
            List<UserDTO> users = userClient.queryUserByIds(userIds);
            userMap = users.stream().collect(Collectors.toMap(UserDTO::getId, user -> user));

        }
        List<QuestionVO> voList = new ArrayList<>(records.size());
        for(InteractionQuestion record : records){
            QuestionVO vo = BeanUtils.copyBean(record, QuestionVO.class);
            voList.add(vo);
            UserDTO userDTO = userMap.get(record.getUserId());
            if(userDTO != null){
                vo.setUserName(userDTO.getUsername());
                vo.setUserIcon(userDTO.getIcon());
            }
           InteractionReply reply = replyMap.get(record.getLatestAnswerId());
            if(reply != null){
                vo.setLatestReplyContent(reply.getContent());
                if(!reply.getAnonymity()){
                    UserDTO  user= userMap.get(reply.getUserId());
                    vo.setLatestReplyUser(user.getName());
                }

            }

        }
        return PageDTO.of(page, voList);
    }

    @Override
    public QuestionVO getQuestionById(Long id) {
        InteractionQuestion question = getById(id);
        if(question == null||question.getHidden()){
            return null;
        }
        UserDTO user = null;
        if(!question.getAnonymity()){
           user = userClient.queryUserById(question.getUserId());
        }
        QuestionVO vo = BeanUtils.copyBean(question, QuestionVO.class);
        if(user != null){
            vo.setUserName(user.getName());
            vo.setUserIcon(user.getIcon());
        }
        return vo;
    }

    @Override
    public PageDTO<QuestionAdminVO> queryQuestionPageAdmin(QuestionAdminPageQuery query) {
        List<Long> courseIds = null;
        if(StringUtils.isNotBlank(query.getCourseName())){
            courseIds = searchClient.queryCoursesIdByName(query.getCourseName());
            if(CollUtils.isEmpty(courseIds)){
                return PageDTO.empty(0L,0L);
            }
        }
        Integer status = query.getStatus();
        LocalDateTime begin = query.getBeginTime();
        LocalDateTime end = query.getEndTime();
        Page<InteractionQuestion> page = lambdaQuery()
                .in(courseIds != null, InteractionQuestion::getCourseId, courseIds)
                .eq(status != null, InteractionQuestion::getStatus, status)
                .gt(begin != null, InteractionQuestion::getCreateTime, begin)
                .lt(end != null, InteractionQuestion::getCreateTime, end)
                .page(query.toMpPageDefaultSortByCreateTimeDesc());
        List<InteractionQuestion> records = page.getRecords();
        if(CollUtils.isEmpty(records)){
            return PageDTO.empty(page);
        }

        Set<Long> userIds = new HashSet<>();
        Set<Long> cIds = new HashSet<>();
        Set<Long> cataIds = new HashSet<>();
        for(InteractionQuestion record : records){
            userIds.add(record.getUserId());
            cIds.add(record.getCourseId());
            cataIds.add(record.getChapterId());
            cataIds.add(record.getSectionId());
        }
        List<UserDTO> users = userClient.queryUserByIds(userIds);
        Map<Long, UserDTO> userMap = new HashMap<>(users.size());
        if(CollUtils.isNotEmpty(users)){
            userMap = users.stream().collect(Collectors.toMap(UserDTO::getId, user -> user));
        }
        List<CourseSimpleInfoDTO> cInfos = courseClient.getSimpleInfoList(cIds);
        Map<Long,CourseSimpleInfoDTO> cInfoMap = new HashMap<>(cInfos.size());
        if(CollUtils.isNotEmpty(cInfos)){
            cInfoMap = cInfos.stream().collect(Collectors.toMap(CourseSimpleInfoDTO::getId, course -> course));
        }
        List<CataSimpleInfoDTO> catas = catalogueClient.batchQueryCatalogue(cataIds);
        Map<Long, String> cataMap = new HashMap<>(catas.size());
        if(CollUtils.isNotEmpty(catas)){
            cataMap = catas.stream().collect(Collectors.toMap(CataSimpleInfoDTO::getId, CataSimpleInfoDTO::getName));
        }
        List<QuestionAdminVO> voList = new ArrayList<>(records.size());
        for(InteractionQuestion record : records){
            QuestionAdminVO vo = BeanUtils.copyBean(record, QuestionAdminVO.class);
            voList.add(vo);
            UserDTO userDTO = userMap.get(record.getUserId());
            if(userDTO != null){
                vo.setUserName(userDTO.getName());
            }
            CourseSimpleInfoDTO course = cInfoMap.get(record.getCourseId());
            if(course != null){
                vo.setCourseName(course.getName());
                vo.setCategoryName(categoryCache.getCategoryNames(course.getCategoryIds()));
            }
            vo.setChapterName(cataMap.getOrDefault(record.getChapterId(),""));
            vo.setSectionName(cataMap.getOrDefault(record.getSectionId(),""));
        }
        return PageDTO.of(page, voList);
    }

    @Override
    public QuestionAdminVO queryQuestionAdmin(Long id) {
        InteractionQuestion question = getById(id);
        if(question == null){
            throw new BadRequestException("互动问题不存在");
        }
        QuestionAdminVO vo = BeanUtils.copyBean(question, QuestionAdminVO.class);
        question.setId(id);
        question.setStatus(QuestionStatus.CHECKED);
        updateById(question);
        Long userId = question.getUserId();
        UserDTO user = userClient.queryUserById(userId);
        if(user != null){
            vo.setUserName(user.getName());
            vo.setUserIcon(user.getIcon());
        }
        Long courseId = question.getCourseId();
        CourseFullInfoDTO cInfo = courseClient.getCourseInfoById(courseId,false,true);
        if(cInfo != null){
            vo.setCourseName(cInfo.getName());
            vo.setCategoryName(categoryCache.getCategoryNames(cInfo.getCategoryIds()));
        }
        List<UserDTO> users = null;
        if (cInfo != null) {
            users = userClient.queryUserByIds(cInfo.getTeacherIds());
        }
        if(CollUtils.isNotEmpty(users)){
            String teacherName = null;
            if (users != null) {
                teacherName = users.stream()
                        .map(UserDTO::getName)
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining("/"));
            }
            vo.setUserName(teacherName);
        }
        Set<Long> cataIds = new HashSet<>();
        cataIds.add(question.getChapterId());
        cataIds.add(question.getSectionId());
        List<CataSimpleInfoDTO> catas = catalogueClient.batchQueryCatalogue(cataIds);
        Map<Long,String> cataMap = new HashMap<>(catas.size());
        if(CollUtils.isNotEmpty(catas)){
            cataMap = catas.stream().collect(Collectors.toMap(CataSimpleInfoDTO::getId, CataSimpleInfoDTO::getName));
        }
        vo.setChapterName(cataMap.getOrDefault(question.getChapterId(),""));
        vo.setSectionName(cataMap.getOrDefault(question.getSectionId(),""));
        return vo;
    }
}
