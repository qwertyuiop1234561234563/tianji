package com.tianji.promotion.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianji.api.cache.CategoryCache;
import com.tianji.common.domain.dto.PageDTO;
import com.tianji.common.exceptions.BadRequestException;
import com.tianji.common.exceptions.BizIllegalException;
import com.tianji.common.utils.*;
import com.tianji.promotion.constants.PromotionConstants;
import com.tianji.promotion.domain.dto.CouponFormDTO;
import com.tianji.promotion.domain.dto.CouponIssueFormDTO;
import com.tianji.promotion.domain.po.Coupon;
import com.tianji.promotion.domain.po.CouponScope;
import com.tianji.promotion.domain.po.UserCoupon;
import com.tianji.promotion.domain.query.CouponQuery;
import com.tianji.promotion.domain.vo.CouponDetailVO;
import com.tianji.promotion.domain.vo.CouponPageVO;
import com.tianji.promotion.domain.vo.CouponScopeVO;
import com.tianji.promotion.domain.vo.CouponVO;
import com.tianji.promotion.enums.CouponStatus;
import com.tianji.promotion.enums.ObtainType;
import com.tianji.promotion.enums.UserCouponStatus;
import com.tianji.promotion.mapper.CouponMapper;
import com.tianji.promotion.service.ICouponScopeService;
import com.tianji.promotion.service.ICouponService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tianji.promotion.service.IExchangeCodeService;
import com.tianji.promotion.service.IUserCouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 优惠券的规则信息 服务实现类
 * </p>
 *
 * @author foryou
 * @since 2025-12-15
 */
@Service
@RequiredArgsConstructor
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements ICouponService {

    private final ICouponScopeService scopeService;
    private final IExchangeCodeService codeService;
    private final CategoryCache categoryCache;
    private final IUserCouponService userCouponService;
    private final StringRedisTemplate redisTemplate;

    @Transactional
    @Override
    public void saveCoupon(CouponFormDTO dto) {
        Coupon coupon = BeanUtils.copyBean(dto, Coupon.class);
        save(coupon);
        if(!dto.getSpecific()){
            return;
        }
        Long couponId = coupon.getId();
        List<Long> scopes = dto.getScopes();
        if (CollUtils.isEmpty(scopes)) {
            throw new BadRequestException("限定范围不能为空！！！");
        }
        List<CouponScope> list = scopes.stream().map(bizId ->
                new CouponScope().setBizId(bizId).setCouponId(couponId)).collect(Collectors.toList());
        scopeService.saveBatch(list);
    }

    @Override
    public PageDTO<CouponPageVO> queryCouponByPage(CouponQuery query) {
        Integer status = query.getStatus();
        String name = query.getName();
        Integer type = query.getType();
        Page<Coupon> page = lambdaQuery().eq(status != null, Coupon::getStatus, status)
                .eq(type != null, Coupon::getDiscountType, type)
                .like(StringUtils.isNotBlank(name), Coupon::getName, name)
                .page(query.toMpPageDefaultSortByCreateTimeDesc());
        List<Coupon> records = page.getRecords();
        if(CollUtils.isEmpty(records)){
            return PageDTO.empty(page);
        }
        List<CouponPageVO> voList = BeanUtils.copyList(records, CouponPageVO.class);
        return PageDTO.of(page, voList);
    }

    @Override
    public void beginIssue(CouponIssueFormDTO dto) {
        Coupon coupon = getById(dto.getId());
        if(coupon == null){
            throw new BadRequestException("优惠券不存在！！！");
        }
        if(coupon.getStatus() != CouponStatus.DRAFT && coupon.getStatus() != CouponStatus.PAUSE){
            throw new BadRequestException("优惠券状态异常！！！");
        }
        LocalDateTime issueBeginTime = dto.getIssueBeginTime();
        LocalDateTime now = LocalDateTime.now();
        boolean isBegin = issueBeginTime == null || !issueBeginTime.isAfter(now);
        Coupon c = BeanUtils.copyBean(dto, Coupon.class);
        if(isBegin){
            c.setStatus(CouponStatus.ISSUING);
            c.setIssueBeginTime(now);
        }else {
            c.setStatus(CouponStatus.UN_ISSUE);
        }
        updateById(c);
        if(isBegin){
            coupon.setIssueBeginTime(c.getIssueBeginTime());
            coupon.setIssueEndTime(c.getIssueEndTime());
            cacheCouponInfo(coupon);
        }
        if(coupon.getObtainWay() == ObtainType.ISSUE && coupon.getStatus() == CouponStatus.DRAFT){
            coupon.setIssueEndTime(c.getIssueEndTime());
            codeService.asyncGenerateCode(coupon);

        }
    }

    private void cacheCouponInfo(Coupon coupon) {
        Map<String,String> map = new HashMap<>(4);
        map.put("issueBeginTime", String.valueOf(DateUtils.toEpochMilli(coupon.getIssueBeginTime())));
        map.put("issueEndTime", String.valueOf(DateUtils.toEpochMilli(coupon.getIssueEndTime())));
        map.put("totalNum", String.valueOf(coupon.getTotalNum()));
        map.put("userLimit", String.valueOf(coupon.getUserLimit()));

        redisTemplate.opsForHash().putAll(PromotionConstants.COUPON_CACHE_KEY_PREFIX + coupon.getId(),map);
    }

    @Override
    public void updateCoupon(Long id, CouponFormDTO coupon) {
        Coupon c = getById(id);
        if(c == null){
            throw new BadRequestException("优惠券不存在！！！");
        }
        if(c.getStatus() != CouponStatus.DRAFT){
            throw new BadRequestException("优惠券状态异常！！！");
        }
        Coupon bean = BeanUtils.copyBean(coupon, Coupon.class);
        bean.setId(id);
        updateById(bean);
        if(c.getSpecific()){
            scopeService.lambdaUpdate()
                    .eq(CouponScope::getCouponId, id)
                    .remove();
        }
        if(coupon.getSpecific() && CollUtils.isNotEmpty(coupon.getScopes())){
            List<CouponScope> list = coupon.getScopes().stream()
                    .map(bizId -> new CouponScope().setBizId(bizId).setCouponId(id))
                    .collect(Collectors.toList());
            scopeService.saveBatch(list);
        }
    }

    @Override
    public void deleteCoupon(Long id) {
        Coupon coupon = getById(id);
        if(coupon == null){
            throw new BadRequestException("优惠券不存在！！！");
        }
        if(coupon.getStatus() != CouponStatus.DRAFT){
            throw new BadRequestException("优惠券状态异常！！！");
        }
        removeById(id);
    }

    @Override
    @Transactional
    public CouponDetailVO getCouponDetailById(Long id) {
        Coupon coupon = getById(id);
        if(coupon == null){
            throw new BadRequestException("优惠券不存在！！！");
        }
        CouponDetailVO vo = BeanUtils.copyBean(coupon, CouponDetailVO.class);
        if (coupon.getSpecific()){
            return vo;
        }
        List<CouponScope> couponScopes = scopeService.lambdaQuery().
                eq(CouponScope::getCouponId, id).list();
        if(CollUtils.isNotEmpty(couponScopes)){
            return vo;
        }
        Set<Long> bizIds = couponScopes.stream().map(CouponScope::getBizId).collect(Collectors.toSet());
        if(CollUtils.isEmpty(bizIds)){
            throw new BadRequestException("业务id为空！！！");
        }
        List<CouponScopeVO> scopeVOS = bizIds.stream()
                .map(bizId -> new CouponScopeVO(bizId , categoryCache.getNameByLv3Id(bizId)))
                .collect(Collectors.toList());
        vo.setScopes(scopeVOS);
        return vo;
    }

    @Override
    @Transactional
    public void pauseIssueCoupon(Long id) {
        Coupon coupon = getById(id);
        if(coupon == null){
            throw new BadRequestException("优惠券不存在！！！");
        }
        if(coupon.getStatus() != CouponStatus.ISSUING && coupon.getStatus() != CouponStatus.UN_ISSUE){
            return;
        }
        boolean success = lambdaUpdate().eq(Coupon::getId, id)
                .set(Coupon::getStatus, CouponStatus.PAUSE)
                .in(Coupon::getStatus, CouponStatus.ISSUING, CouponStatus.UN_ISSUE)
                .update();
        if(!success){
            log.error("重复暂停优惠劵");
        }
        redisTemplate.delete(PromotionConstants.COUPON_CACHE_KEY_PREFIX + id);
    }

    @Override
    public List<CouponVO> queryIssuingCoupons() {
        List<Coupon> coupons = lambdaQuery()
                .eq(Coupon::getStatus, CouponStatus.ISSUING)
                .eq(Coupon::getObtainWay,ObtainType.PUBLIC)
                .list();
        if(CollUtils.isEmpty(coupons)){
            return CollUtils.emptyList();
        }
        List<Long> couponIds = coupons.stream().map(Coupon::getId).collect(Collectors.toList());
        List<UserCoupon> userCoupons = userCouponService.lambdaQuery()
                .eq(UserCoupon::getUserId, UserContext.getUser())
                .in(UserCoupon::getCouponId, couponIds)
                .list();
        Map<Long, Long> issuedMap = userCoupons.stream().collect(Collectors.
                groupingBy(UserCoupon::getCouponId,Collectors.counting()));
        Map<Long, Long> unusedMap = userCoupons.stream()
                .filter(userCoupon -> userCoupon.getStatus() == UserCouponStatus.UNUSED)
                .collect(Collectors.
                groupingBy(UserCoupon::getCouponId,Collectors.counting()));
        List<CouponVO> list = new ArrayList<>(coupons.size());
        for(Coupon c : coupons){
            CouponVO vo = BeanUtils.copyBean(c, CouponVO.class);
            list.add(vo);
            vo.setAvailable(c.getIssueNum()<c.getTotalNum()
                && issuedMap.getOrDefault(c.getId(),0L)<c.getUserLimit()
            );
            vo.setReceived(unusedMap.getOrDefault(c.getId(),0L) > 0);
        }
        return list;
    }
}
