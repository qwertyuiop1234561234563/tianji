package com.tianji.learning.service.impl;

import com.tianji.learning.domain.po.PointsBoardSeason;
import com.tianji.learning.domain.vo.PointsBoardSeasonVO;
import com.tianji.learning.mapper.PointsBoardSeasonMapper;
import com.tianji.learning.service.IPointsBoardSeasonService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author foryou
 * @since 2025-11-30
 */
@Service
public class PointsBoardSeasonServiceImpl extends ServiceImpl<PointsBoardSeasonMapper, PointsBoardSeason> implements IPointsBoardSeasonService {

    @Override
    public List<PointsBoardSeasonVO> queryPointsBoardSeasons() {
        List<PointsBoardSeason> list = list();
        List<PointsBoardSeasonVO> vos = new ArrayList<>(list.size());
        for (PointsBoardSeason record : list) {
            PointsBoardSeasonVO vo = new PointsBoardSeasonVO();
            vo.setId(record.getId());
            vo.setName(record.getName());
            vo.setBeginTime(record.getBeginTime());
            vo.setEndTime(record.getEndTime());
            vos.add(vo);
        }
        return vos;
    }
}
