package com.petshop.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petshop.common.exception.BusinessException;
import com.petshop.order.entity.PointsLog;
import com.petshop.order.mapper.PointsLogMapper;
import com.petshop.user.dto.UpdateProfileRequest;
import com.petshop.user.dto.UserVO;
import com.petshop.user.entity.MemberLevel;
import com.petshop.user.entity.User;
import com.petshop.user.mapper.MemberLevelMapper;
import com.petshop.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PointsLogMapper pointsLogMapper;
    private final MemberLevelMapper memberLevelMapper;

    public UserVO profile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return UserVO.from(user);
    }

    @Transactional
    public UserVO updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getBirthday() != null) {
            user.setBirthday(request.getBirthday());
        }
        if (request.getPetInfo() != null) {
            user.setPetInfo(request.getPetInfo());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        userMapper.updateById(user);
        return UserVO.from(user);
    }

    public List<PointsLog> pointsLogs(Long userId) {
        return pointsLogMapper.selectList(new LambdaQueryWrapper<PointsLog>()
                .eq(PointsLog::getUserId, userId)
                .orderByDesc(PointsLog::getCreateTime)
                .last("LIMIT 50"));
    }

    public List<MemberLevel> memberLevels() {
        return memberLevelMapper.selectList(new LambdaQueryWrapper<MemberLevel>()
                .orderByAsc(MemberLevel::getLevel));
    }

    @Transactional
    public void addPoints(Long userId, int points, String type, String remark) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        user.setPoints(Math.max(0, (user.getPoints() == null ? 0 : user.getPoints()) + points));
        user.setGrowth(Math.max(0, (user.getGrowth() == null ? 0 : user.getGrowth()) + points / 10));
        int level = calcLevel(user.getGrowth());
        if (level > (user.getMemberLevel() == null ? 1 : user.getMemberLevel())) {
            user.setMemberLevel(level);
        }
        userMapper.updateById(user);

        PointsLog log = new PointsLog();
        log.setUserId(userId);
        log.setPoints(points);
        log.setType(type);
        log.setRemark(remark);
        pointsLogMapper.insert(log);
    }

    public void deductPoints(Long userId, int points) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getPoints() == null || user.getPoints() < points) {
            throw new BusinessException("积分不足");
        }
        user.setPoints(user.getPoints() - points);
        userMapper.updateById(user);
    }

    public void refundPoints(Long userId, int points) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPoints((user.getPoints() == null ? 0 : user.getPoints()) + points);
            userMapper.updateById(user);
        }
    }

    private int calcLevel(int growth) {
        if (growth >= 20000) return 4;
        if (growth >= 5000) return 3;
        if (growth >= 1000) return 2;
        return 1;
    }
}
