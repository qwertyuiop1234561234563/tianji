package com.tianji.learning.constants;

public interface RedisConstants {
    /**
     * 积分赛季缓存key前缀
     * 格式：boards:202301
     */
    String POINTS_BOARD_KEY_PREFIX = "boards:";

    /**
     * 签到记录缓存key前缀
     * 格式：sign:uid:110:202301
     */
    String SIGN_RECORD_KEY_PREFIX = "sign:uid:";

}
