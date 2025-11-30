package com.tianji.learning.mq;


import com.tianji.api.dto.remark.LikeTimesDTO;
import com.tianji.common.constants.MqConstants;
import com.tianji.learning.domain.po.InteractionReply;
import com.tianji.learning.service.IInteractionReplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class LikeTimesChsngeListener {

    private final IInteractionReplyService iInteractionReplyService;
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "qa.like.times.queue",durable = "true"),
            exchange = @Exchange(name = MqConstants.Exchange.LIKE_RECORD_EXCHANGE,type = ExchangeTypes.TOPIC),
            key = MqConstants.Key.QA_LIKED_TIMES_KEY
    ))
    public void listenReplyLikeTimesChange(List<LikeTimesDTO> likedTimesDTOList) {
        log.debug("监听到回答或评论的点赞变更的消息");
        List<InteractionReply> list = new ArrayList<>(likedTimesDTOList.size());
        for (LikeTimesDTO likedTimesDTO : likedTimesDTOList) {
            InteractionReply r =  new InteractionReply();
            r.setId(likedTimesDTO.getBizId());
            r.setLikedTimes(likedTimesDTO.getLikeTimes());
            list.add(r);
        }
        iInteractionReplyService.updateBatchById(list);

    }
}
