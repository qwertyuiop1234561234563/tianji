package com.tianji.remark.service.impl;

import com.tianji.api.dto.remark.LikeTimesDTO;
import com.tianji.common.autoconfigure.mq.RabbitMqHelper;
import com.tianji.common.utils.BeanUtils;
import com.tianji.common.utils.StringUtils;
import com.tianji.common.utils.UserContext;
import com.tianji.remark.domain.dto.LikeRecordFormDTO;
import com.tianji.remark.domain.po.LikedRecord;
import com.tianji.remark.mapper.LikedRecordMapper;
import com.tianji.remark.service.ILikedRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.tianji.common.constants.MqConstants.Exchange.LIKE_RECORD_EXCHANGE;
import static com.tianji.common.constants.MqConstants.Key.LIKED_TIMES_KEY_TEMPLATE;

/**
 * <p>
 * 点赞记录表 服务实现类
 * </p>
 *
 * @author foryou
 * @since 2025-11-29
 */
//@Service
//@RequiredArgsConstructor
//public class LikedRecordServiceImpl extends ServiceImpl<LikedRecordMapper, LikedRecord> implements ILikedRecordService {
//
//    private final RabbitMqHelper mqHelper;
//
//    @Override
//    public void addLikedRecord(LikeRecordFormDTO likedRecord) {
//        boolean success = likedRecord.getLiked() ? like(likedRecord) : unlike(likedRecord);
//        if (!success) {
//            return;
//        }
//        Integer likeTimes = Math.toIntExact(lambdaQuery()
//                .eq(LikedRecord::getBizId, likedRecord.getBizId())
//                .count());
//        // 发送mq消息
//        mqHelper.send(LIKE_RECORD_EXCHANGE,
//                StringUtils.format(LIKED_TIMES_KEY_TEMPLATE, likedRecord.getBizType()),
//                LikeTimesDTO.of(likedRecord.getBizId(), likeTimes));
//    }
//
//    @Override
//    public Set<Long> isBizLiked(List<Long> bizIds) {
//        Long userId = UserContext.getUser();
//        List<LikedRecord> list = lambdaQuery()
//                .eq(LikedRecord::getUserId, userId)
//                .in(LikedRecord::getBizId, bizIds)
//                .list();
//        Set<Long> likedBizIds = list.stream()
//                .map(LikedRecord::getBizId)
//                .collect(Collectors.toSet());
//        return likedBizIds;
//    }
//
//    private boolean unlike(LikeRecordFormDTO likedRecord) {
//        return remove(lambdaQuery()
//                .eq(LikedRecord::getUserId, UserContext.getUser())
//                .eq(LikedRecord::getBizId, likedRecord.getBizId()));
//    }
//    private boolean like(LikeRecordFormDTO likedRecord) {
//        int count = Math.toIntExact(lambdaQuery()
//                .eq(LikedRecord::getUserId, UserContext.getUser())
//                .eq(LikedRecord::getBizId, likedRecord.getBizId())
//                .count());
//        if (count > 0) {
//            return false;
//        }
//        LikedRecord record = BeanUtils.copyBean(likedRecord, LikedRecord.class);
//        record.setUserId(UserContext.getUser());
//        save(record);
//        return true;
//    }
//}
