package edu.fdzc.mall.product.service;

/**
 * 用户信息查询接口（由user模块实现）
 */
public interface UserInfoService {

    /**
     * 获取用户ID
     */
    Long getCurrentUserId();

    /**
     * 获取用户角色
     */
    String getCurrentUserRole();

    /**
     * 检查用户是否为商家
     */
    boolean isMerchant();

    /**
     * 检查用户是否为管理员
     */
    boolean isAdmin();
    String getCurrentUsername();    // 确保有这个
    boolean isLoggedIn();           // 确保有这个
}