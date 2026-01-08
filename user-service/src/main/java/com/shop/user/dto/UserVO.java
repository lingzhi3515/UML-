package com.shop.user.dto;

import lombok.Data;

/**
 * 用户视图对象（返回给前端的）
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;

    /**
     * 简单的登录token（实际项目应该用JWT）
     */
    private String token;

    public UserVO() {}

    public UserVO(Long id, String username, String nickname) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        // 生成简单token：用户ID + 时间戳
        this.token = id + "_" + System.currentTimeMillis();
    }
}