package com.tianji.learning.handler;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.tianji.common.utils.CollUtils;
import com.tianji.learning.constants.LearningConstants;
import com.tianji.learning.domain.po.PointsBoardSeason;
import com.tianji.learning.domain.po.PointsRecord;
import com.tianji.learning.service.IPointsBoardSeasonService;
import com.tianji.learning.service.IPointsRecordService;
import com.tianji.learning.utils.TableInfoContext;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Component
public class PointsRecordSeasonMigrateHandler {
    private final IPointsBoardSeasonService pointsBoardSeasonService;
    private final IPointsRecordService pointsRecordService;

    @XxlJob("createRecordTableJob")
    public void createPointsRecordTableOfLastSeason() {
        log.debug("正在执行创建上赛季积分明细任务");
        LocalDateTime time = LocalDateTime.now().minusMonths(1);
        PointsBoardSeason one = pointsBoardSeasonService.lambdaQuery()
                .le(PointsBoardSeason::getBeginTime,time)
                .ge(PointsBoardSeason::getEndTime,time)
                .one();
        if(one==null){
            return;
        }
        pointsRecordService.createPointsRecordLastestTable(one.getId());
    }

    @XxlJob("savePointsRecord2NewTableJob")
    public void savePointsRecord2NewTable() {
        log.debug("正在执行保存积分明细任务");
        LocalDate time = LocalDate.now().minusMonths(1);
        PointsBoardSeason one = pointsBoardSeasonService.lambdaQuery()
                .le(PointsBoardSeason::getBeginTime,time)
                .ge(PointsBoardSeason::getEndTime,time)
                .one();
        if(one==null){
            return;
        }
        LocalDateTime lastSeasonBeginTime = one.getBeginTime().atStartOfDay();
        LocalDateTime lastSeasonEndTime = one.getEndTime().atStartOfDay();
        String tableName = LearningConstants.POINTS_RECORD_TABLE_PREFIX + one.getId();
        int shardIndex = XxlJobHelper.getShardIndex();
        int shardTotal = XxlJobHelper.getShardTotal();

        int pageNo = shardIndex + 1;
        int pageSize = 1000;
        List<PointsRecord> pointsRecords = new ArrayList<>();
        while (true) {
            QueryWrapper<PointsRecord> queryWrapper = new QueryWrapper<>();
            queryWrapper.between("create_time", lastSeasonBeginTime, lastSeasonEndTime);
            queryWrapper.last("limit " + (pageNo - 1) * pageSize + "," + pageSize);
            List<PointsRecord> list = pointsRecordService.list(queryWrapper);
            if (CollUtils.isEmpty(list)) {
                break;
            }
            pointsRecords.addAll(list);
            pageNo+=shardTotal;
        }
        TableInfoContext.setInfo(tableName);
        pointsRecordService.saveBatch(pointsRecords);
        TableInfoContext.remove();
    }

    @XxlJob("clearLastSeasonPointsRecordJob")
    public void clearLastSeasonPointsRecordJob() {
        LocalDateTime time = LocalDateTime.now().minusMonths(1);
        PointsBoardSeason one = pointsBoardSeasonService.lambdaQuery()
                .le(PointsBoardSeason::getBeginTime,time)
                .ge(PointsBoardSeason::getEndTime,time)
                .one();
        if(one==null){
            return;
        }
        LocalDateTime lastSeasonBeginTime = one.getBeginTime().atStartOfDay();
        LocalDateTime lastSeasonEndTime = one.getEndTime().atStartOfDay();
       QueryWrapper<PointsRecord> queryWrapper = new QueryWrapper<>();
       queryWrapper.between("create_time", lastSeasonBeginTime, lastSeasonEndTime);
       pointsRecordService.remove(queryWrapper);
    }
}
