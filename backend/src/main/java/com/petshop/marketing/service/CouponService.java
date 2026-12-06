package com.petshop.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.common.exception.BusinessException;
import com.petshop.marketing.entity.CouponTemplate;
import com.petshop.marketing.entity.UserCoupon;
import com.petshop.marketing.mapper.CouponTemplateMapper;
import com.petshop.marketing.mapper.UserCouponMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponTemplateMapper templateMapper;
    private final UserCouponMapper userCouponMapper;

    public List<CouponTemplate> available() {
        LocalDateTime now = LocalDateTime.now();
        return templateMapper.selectList(new LambdaQueryWrapper<CouponTemplate>()
                .eq(CouponTemplate::getStatus, 1)
                .le(CouponTemplate::getStartTime, now)
                .ge(CouponTemplate::getEndTime, now)
                .orderByAsc(CouponTemplate::getThreshold));
    }

    public List<UserCoupon> mine(Long userId) {
        List<UserCoupon> list = userCouponMapper.selectList(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .orderByAsc(UserCoupon::getStatus)
                .orderByDesc(UserCoupon::getReceiveTime));
        LocalDateTime now = LocalDateTime.now();
        for (UserCoupon coupon : list) {
            CouponTemplate template = templateMapper.selectById(coupon.getTemplateId());
            if (template != null) {
                coupon.setName(template.getName());
                coupon.setType(template.getType());
                coupon.setThreshold(template.getThreshold());
                coupon.setDiscount(template.getDiscount());
                coupon.setDescription(template.getDescription());
            }
            if (coupon.getStatus() == 0 && coupon.getExpireTime() != null && coupon.getExpireTime().isBefore(now)) {
                coupon.setStatus(2);
                userCouponMapper.updateById(coupon);
            }
        }
        return list;
    }

    @Transactional
    public UserCoupon claim(Long userId, Long templateId) {
        CouponTemplate template = templateMapper.selectById(templateId);
        if (template == null || template.getStatus() != 1) {
            throw new BusinessException("优惠券不存在");
        }
        LocalDateTime now = LocalDateTime.now();
        if (template.getStartTime() != null && template.getStartTime().isAfter(now)) {
            throw new BusinessException("优惠券尚未开始领取");
        }
        if (template.getEndTime() != null && template.getEndTime().isBefore(now)) {
            throw new BusinessException("优惠券已过期");
        }
        if (template.getTotal() != null && template.getReceived() != null
                && template.getReceived() >= template.getTotal()) {
            throw new BusinessException("优惠券已被领完");
        }
        Long claimed = userCouponMapper.selectCount(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getTemplateId, templateId));
        if (claimed != null && claimed > 0) {
            throw new BusinessException("您已领取过该优惠券");
        }
        UserCoupon coupon = new UserCoupon();
        coupon.setUserId(userId);
        coupon.setTemplateId(templateId);
        coupon.setStatus(0);
        coupon.setExpireTime(template.getEndTime());
        userCouponMapper.insert(coupon);

        template.setReceived((template.getReceived() == null ? 0 : template.getReceived()) + 1);
        templateMapper.updateById(template);
        return coupon;
    }
}
