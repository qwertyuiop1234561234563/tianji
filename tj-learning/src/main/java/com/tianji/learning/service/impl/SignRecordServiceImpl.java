package com.tianji.learning.service.impl;

import com.github.xiaoymin.knife4j.core.util.CollectionUtils;
import com.tianji.common.autoconfigure.mq.RabbitMqHelper;
import com.tianji.common.constants.MqConstants;
import com.tianji.common.exceptions.BizIllegalException;
import com.tianji.common.utils.BooleanUtils;
import com.tianji.common.utils.CollUtils;
import com.tianji.common.utils.DateUtils;
import com.tianji.common.utils.UserContext;
import com.tianji.learning.constants.RedisConstants;
import com.tianji.learning.domain.vo.SignRecordVO;
import com.tianji.learning.domain.vo.SignResultVO;
import com.tianji.learning.mq.message.SignInMessage;
import com.tianji.learning.service.ISignRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SignRecordServiceImpl implements ISignRecordService {

    private final StringRedisTemplate redisTemplate;
    private final RabbitMqHelper mqHelper;
    @Override
    public SignResultVO addSignRecords() {
        Long userId = UserContext.getUser();
        LocalDate now = LocalDate.now();
        String key = RedisConstants.SIGN_RECORD_KEY_PREFIX
                + userId
                + now.format(DateUtils.SIGN_DATE_SUFFIX_FORMATTER);
        int offset = now.getDayOfMonth() - 1;
        Boolean exits = redisTemplate.opsForValue().setBit(key, offset, true);
        if(BooleanUtils.isTrue(exits)){
            throw new BizIllegalException("您已经签到过了");
        }
        int signDays = countSignDays(key,now.getDayOfMonth());
        int rewardPoints = 0;
        switch (signDays) {
            case 7:
                rewardPoints = 10;
                break;
            case 14:
                rewardPoints = 20;
                break;
            case 28:
                rewardPoints = 40;
                break;
        }
        mqHelper.send(MqConstants.Exchange.LEARNING_EXCHANGE,
                MqConstants.Key.SIGN_IN,
                SignInMessage.of(userId, rewardPoints+1));
        SignResultVO signResultVO = new SignResultVO();
        signResultVO.setSignDays(signDays);
        signResultVO.setRewardPoints(rewardPoints);
        return signResultVO;
    }
    @Override
    public SignRecordVO getSignRecords() {
        Long userId = UserContext.getUser();
        LocalDate now = LocalDate.now();
        String format = now.format(DateTimeFormatter.ofPattern("yyyyMM"));
        String key = RedisConstants.SIGN_RECORD_KEY_PREFIX + userId.toString()
                + format;
        Boolean getBit = redisTemplate.opsForValue().getBit(key, now.getDayOfMonth() - 1);
        if(BooleanUtils.isFalse(getBit)){
            throw new BizIllegalException("签到记录不存在");
        }
        List<Byte> signRecords = signRecordDays(key,now.getDayOfMonth());
        log.debug("转换后签到记录：{}", signRecords); // 实际输出列表

        //4.封装返回
        SignRecordVO vo = new SignRecordVO();
        vo.setSignDays(countSignDays(key, now.getDayOfMonth()));
        vo.setSignRecords(signRecords);
        return vo;
    }

    private List<Byte> signRecordDays(String key, int dayOfMonth) {
        //1、获取本月第一天到今天所有的签到数据  bitField得到的是十进制
        List<Long> bitField = redisTemplate.opsForValue()
                .bitField(key, BitFieldSubCommands.create()
                        .get(BitFieldSubCommands
                                .BitFieldType
                                .unsigned(dayOfMonth))
                        .valueAt(0));
        if (CollUtils.isEmpty(bitField)) {
            return CollUtils.emptyList();
        }
        Long num = bitField.get(0); //本月第一天到今天所有的签到数据  拿到十进制数据
        log.debug("本月第一天到今天所有的签到数据：{}", num);

        //2、num转二进制，每天签到情况（与运算、右移） 0代表未签到，1代表已签到
        List<Byte> list = new ArrayList<>();
        for (int day = 0; day < dayOfMonth; day++) {
            list.add((byte) (num & 1));
            num = num >>> 1;
        }
        Collections.reverse(list); // 按日期顺序调整
        return list;
    }
    private int countSignDays(String key, int len) {
        List<Long> result = redisTemplate.opsForValue().bitField(key, BitFieldSubCommands.create()
                .get(BitFieldSubCommands.BitFieldType.unsigned(len)).valueAt(0));
        if(CollUtils.isEmpty(result)){
            return 0;
        }
        int num = result.get(0).intValue();
        int count = 0;
        while((num & 1) == 1){
            num >>>= 1;
            count++;
        }
        return count;
    }
}
