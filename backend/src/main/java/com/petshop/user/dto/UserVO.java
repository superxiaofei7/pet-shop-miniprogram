package com.petshop.user.dto;

import com.petshop.user.entity.User;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private Integer memberLevel;
    private String memberName;
    private Integer growth;
    private Integer points;
    private String petInfo;
    private Integer status;
    private LocalDateTime createTime;

    public static UserVO from(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        vo.setBirthday(user.getBirthday());
        vo.setMemberLevel(user.getMemberLevel());
        vo.setGrowth(user.getGrowth());
        vo.setPoints(user.getPoints());
        vo.setPetInfo(user.getPetInfo());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        vo.setMemberName(switch (user.getMemberLevel() == null ? 1 : user.getMemberLevel()) {
            case 2 -> "银卡会员";
            case 3 -> "金卡会员";
            case 4 -> "钻石会员";
            default -> "普通会员";
        });
        if (vo.getPhone() != null && vo.getPhone().length() == 11) {
            vo.setPhone(vo.getPhone().substring(0, 3) + "****" + vo.getPhone().substring(7));
        }
        return vo;
    }
}
