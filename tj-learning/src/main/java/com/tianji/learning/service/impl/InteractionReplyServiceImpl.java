package com.tianji.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianji.api.client.user.UserClient;
import com.tianji.api.dto.user.UserDTO;
import com.tianji.common.domain.dto.PageDTO;
import com.tianji.common.exceptions.BadRequestException;
import com.tianji.common.utils.BeanUtils;
import com.tianji.common.utils.CollUtils;
import com.tianji.common.utils.UserContext;
import com.tianji.learning.domain.dto.ReplyDTO;
import com.tianji.learning.domain.po.InteractionQuestion;
import com.tianji.learning.domain.po.InteractionReply;
import com.tianji.learning.domain.query.ReplyPageQuery;
import com.tianji.learning.domain.vo.ReplyVO;
import com.tianji.learning.enums.QuestionStatus;
import com.tianji.learning.mapper.InteractionQuestionMapper;
import com.tianji.learning.mapper.InteractionReplyMapper;
import com.tianji.learning.service.IInteractionReplyService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static javax.management.Query.eq;

/**
 * <p>
 * 互动问题的回答或评论 服务实现类
 * </p>
 *
 * @author foryou
 * @since 2025-11-29
 */
@Service
@RequiredArgsConstructor
public class InteractionReplyServiceImpl extends ServiceImpl<InteractionReplyMapper, InteractionReply> implements IInteractionReplyService {

    private final InteractionQuestionMapper questionMapper;
    private final UserClient userClient;
    @Override
    public void saveReply(ReplyDTO replyDTO) {
        Long userId = UserContext.getUser();
        InteractionReply reply = BeanUtils.copyBean(replyDTO, InteractionReply.class);
        reply.setUserId(userId);
        baseMapper.insert(reply);
        if (replyDTO.getAnswerId()==null||replyDTO.getAnswerId()==0){
            questionMapper.update(null,new LambdaUpdateWrapper<InteractionQuestion>()
                    .eq(InteractionQuestion::getId,replyDTO.getQuestionId())
                    .set(InteractionQuestion::getLatestAnswerId,reply.getId())
                    .setSql("answer_times=answer_times+1"));
        }else{
            baseMapper.update(null,new LambdaUpdateWrapper<InteractionReply>()
                    .eq(InteractionReply::getId,replyDTO.getAnswerId())
                    .setSql("reply_times=reply_times+1"));
        }
        if(Boolean.TRUE.equals(replyDTO.getIsStudent())){
            questionMapper.update(null,new LambdaUpdateWrapper<InteractionQuestion>()
                    .eq(InteractionQuestion::getId,reply.getQuestionId())
                    .set(InteractionQuestion::getStatus, QuestionStatus.UN_CHECK));
        }
    }

    @Override
    public PageDTO<ReplyVO> queryReply(ReplyPageQuery query) {
        if(query.getQuestionId()==null&&query.getAnswerId()==null){
            throw new BadRequestException("问题id或回答id不能为空");
        }
        Page<InteractionReply> page = lambdaQuery()
                .eq(query.getQuestionId()!=null,InteractionReply::getQuestionId,query.getQuestionId())
                .eq(query.getAnswerId()!=null,InteractionReply::getAnswerId,query.getAnswerId())
                .page(query.toMpPageDefaultSortByCreateTimeDesc());
        List<InteractionReply> records = page.getRecords();
        if(CollUtils.isEmpty(records)){
            return PageDTO.empty(page);
        }
        Set<Long> userIds = new HashSet<>();
        for(InteractionReply reply:records){
            if(!Boolean.TRUE.equals(reply.getHidden())){
                userIds.add(reply.getUserId());
                if(reply.getAnswerId()!=null&&reply.getAnswerId()!=0){
                    InteractionReply parent = getById(reply.getAnswerId());
                    if(parent!=null){
                        reply.setTargetUserId(parent.getUserId());
                        userIds.add(parent.getUserId());
                    }
                }
            }
        }
        Map<Long, UserDTO> userMap = userClient.queryUserByIds(userIds)
                .stream().collect(Collectors.toMap(UserDTO::getId, u->u));
        List<ReplyVO> voList = new ArrayList<>(records.size());
        for(InteractionReply reply:records){
            if(Boolean.TRUE.equals(reply.getHidden())) continue;
            ReplyVO vo = BeanUtils.copyBean(reply, ReplyVO.class);
            UserDTO user = userMap.get(reply.getUserId());
            if(user!=null&&!vo.getAnonymity()){
                vo.setUserIcon(user.getIcon());
                vo.setUserName(user.getName());
            }
            if(reply.getTargetUserId()!=null){
                UserDTO targetUser = userMap.get(reply.getTargetUserId());
                if(targetUser!=null){
                    vo.setTargetUserName(targetUser.getName());
                }
            }
            // TODO处理点赞信息

            vo.setLikedTimes(reply.getLikedTimes());
            voList.add(vo);
        }
        return PageDTO.of(page,voList);
    }

    @Override
    public PageDTO<ReplyVO> queryReplyAdmin(ReplyPageQuery query) {
        if (query.getQuestionId() == null && query.getAnswerId() == null) {
            throw new BadRequestException("题id和父回答id不能都为空");
        }
        Page<InteractionReply> page = lambdaQuery()
                .eq(query.getQuestionId() != null, InteractionReply::getQuestionId, query.getQuestionId())
                .eq(query.getAnswerId() != null && query.getAnswerId() != 0, InteractionReply::getAnswerId, query.getAnswerId())
                .page(query.toMpPageDefaultSortByCreateTimeDesc());

        List<InteractionReply> records = page.getRecords();
        if (CollUtils.isEmpty(records)) {
            return PageDTO.empty(page);
        }
        Set<Long> userIds = new HashSet<>();
        for (InteractionReply r : records) {
            if (!Boolean.TRUE.equals(r.getHidden())) {
                userIds.add(r.getUserId());
                if (r.getAnswerId() != null && r.getAnswerId() != 0) {
                    InteractionReply parent = getById(r.getAnswerId());
                    if (parent != null) {
                        r.setTargetUserId(parent.getUserId());
                        userIds.add(parent.getUserId());
                    }
                }
            }
        }
        Map<Long, UserDTO> userMap = userClient.queryUserByIds(userIds)
                .stream().collect(Collectors.toMap(UserDTO::getId, u -> u));

        List<ReplyVO> voList = new ArrayList<>(records.size());
        for (InteractionReply r : records) {
            ReplyVO vo = BeanUtils.copyBean(r, ReplyVO.class);
            UserDTO user = userMap.get(r.getUserId());
            if (user != null && !vo.getAnonymity()) {
                vo.setUserIcon(user.getIcon());
                vo.setUserName(user.getName());
            }
            if (r.getTargetUserId() != null) {
                UserDTO targetUser = userMap.get(r.getTargetUserId());
                if (targetUser != null) {
                    vo.setTargetUserName(targetUser.getName());
                }
            }
            // TODO: 设置点赞数 likedTimes、是否已点赞 liked（需要查点赞表）
            vo.setLikedTimes(r.getLikedTimes());
            vo.setLiked(false);

            voList.add(vo);
        }

        return PageDTO.of(page, voList);
    }

    @Override
    public void setReplyHiddenById(Long id, Boolean hidden) {
        lambdaUpdate()
                .set(hidden != null, InteractionReply::getHidden, hidden)
                .eq(InteractionReply::getId, id)
                .update();
    }
}
