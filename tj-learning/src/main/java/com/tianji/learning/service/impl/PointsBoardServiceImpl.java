package com.tianji.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianji.api.client.user.UserClient;
import com.tianji.api.dto.user.UserDTO;
import com.tianji.common.utils.CollUtils;
import com.tianji.common.utils.DateUtils;
import com.tianji.common.utils.UserContext;
import com.tianji.learning.constants.LearningConstants;
import com.tianji.learning.constants.RedisConstants;
import com.tianji.learning.domain.po.PointsBoard;
import com.tianji.learning.domain.query.PointsBoardQuery;
import com.tianji.learning.domain.vo.PointsBoardItemVO;
import com.tianji.learning.domain.vo.PointsBoardVO;
import com.tianji.learning.mapper.PointsBoardMapper;
import com.tianji.learning.service.IPointsBoardService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tianji.learning.utils.TableInfoContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.BoundZSetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import javax.validation.constraints.Min;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.tianji.common.utils.BeanUtils.copyBean;

/**
 * <p>
 * 学霸天梯榜 服务实现类
 * </p>
 *
 * @author foryou
 * @since 2025-11-30
 */
@Service
@RequiredArgsConstructor
public class PointsBoardServiceImpl extends ServiceImpl<PointsBoardMapper, PointsBoard> implements IPointsBoardService {


    private final StringRedisTemplate redisTemplate;
    private final UserClient userClient;
    @Override
    public PointsBoardVO queryPointsBoardSeason(PointsBoardQuery query) {
        Long season = query.getSeason() ;
        boolean isCurrent = season == null || season == 0;
        LocalDateTime now = LocalDateTime.now();
        String key = RedisConstants.POINTS_BOARD_KEY_PREFIX + now.format(DateUtils.POINTS_BOARD_SUFFIX_FORMATTER);
        PointsBoardVO myBoard = isCurrent ?
                queryMyCurrentBoard(key) : //redis
                queryMyHistoryBoard(season); //mysql
        List<PointsBoard> list = isCurrent ?
                queryCurrentBoardList(key,query.getPageNo(),query.getPageSize()) : //redis
                queryHistoryBoardList(query); //mysql

        PointsBoardVO vo = new PointsBoardVO();
        if(myBoard != null){
            vo.setPoints(myBoard.getPoints());
            vo.setRank(myBoard.getRank());
        }
        if(CollUtils.isEmpty(list)){
           return vo;
        }
        Set<Long> uIds = list.stream().map(PointsBoard::getUserId).collect(Collectors.toSet());
        List<UserDTO> users = userClient.queryUserByIds(uIds);
        Map<Long, String> userMap = new HashMap<>(users.size());
        if (CollUtils.isNotEmpty(users)) {
            userMap = users.stream().collect(Collectors.toMap(UserDTO::getId, UserDTO::getName));
        }

        List<PointsBoardItemVO> items = new ArrayList<>(list.size());
        for (PointsBoard board : list) {
            PointsBoardItemVO item = new PointsBoardItemVO();
            item.setPoints(board.getPoints());
            item.setRank(board.getRank());
            item.setName(userMap.getOrDefault(board.getUserId(), ""));
            items.add(item);
        }
        vo.setBoardList(items);
        return vo;
    }

    @Override
    public void createPointsBoardTableBySeason(Integer season) {
        getBaseMapper().createPointsBoardTable(LearningConstants.POINTS_BOARD_TABLE_PREFIX + season);
    }

    private List<PointsBoard> queryHistoryBoardList(PointsBoardQuery query) {
        String tableName = LearningConstants.POINTS_BOARD_TABLE_PREFIX + query.getSeason();
        TableInfoContext.setInfo(tableName);
        Page<PointsBoard> page = page(query.toMpPage());
        List<PointsBoard> list = page.getRecords();
        if(CollUtils.isEmpty(list)){
            return CollUtils.emptyList();
        }
        list.forEach(board -> board.setRank(board.getId().intValue()));
        return list;
    }

    @Override
    public List<PointsBoard> queryCurrentBoardList(String key, @Min(value = 1, message = "页码不能小于1") Integer pageNo, @Min(value = 1, message = "每页查询数量不能小于1") Integer pageSize) {
        int from = (pageNo - 1) * pageSize;
        Set<ZSetOperations.TypedTuple<String>> tuples = redisTemplate.opsForZSet()
                .reverseRangeWithScores(key, from, from + pageSize - 1);
        int rank =  from + 1;
        List<PointsBoard> list =  new ArrayList<>(tuples.size());
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            String userId = tuple.getValue();
            Double points = tuple.getScore();
            PointsBoard board = new PointsBoard();
            if(userId == null || points == null){
                continue;
            }
            board.setUserId(Long.valueOf(userId))
                    .setPoints(points.intValue())
                            .setRank(rank++);
            list.add(board);
        }
        return list;
    }

    private PointsBoardVO queryMyHistoryBoard(Long season) {
        Long userId = UserContext.getUser();
        String tableName = LearningConstants.POINTS_BOARD_TABLE_PREFIX + season;
        TableInfoContext.setInfo(tableName);
        Optional<PointsBoard>  opt = lambdaQuery().eq(PointsBoard::getUserId, userId)
                .oneOpt();
        if(opt.isEmpty()){
            return null;
        }
        PointsBoard board = opt.get();
        board.setRank(board.getId().intValue());
        PointsBoardVO vo = copyBean(board, PointsBoardVO.class);
        return vo;
    }

    private PointsBoardVO queryMyCurrentBoard(String key) {
        BoundZSetOperations<String, String> ops = redisTemplate.boundZSetOps(key);
        String userId = UserContext.getUser().toString();
        Double points = ops.score(userId);
        Long rank = ops.reverseRank(userId);
        PointsBoardVO myBoard = new PointsBoardVO();
        myBoard.setRank(rank != null ? rank.intValue() + 1 : 0);
        myBoard.setPoints(points != null ? points.intValue() : 0);
        return myBoard;
    }
}
