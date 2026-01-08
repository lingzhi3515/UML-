package edu.fdzc.mall.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.fdzc.mall.user.entity.User;
import edu.fdzc.mall.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    /**
     * 用户登录
     */
    public User login(String username, String password) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
                        .eq(User::getPassword, password)
        );
    }

    /**
     * 1. 新增用户
     */
    public boolean addUser(User user) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, user.getUsername())
        );
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        return userMapper.insert(user) > 0;
    }

    /**
     * 2. 修改密码
     */
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证旧密码
        if (!user.getPassword().equals(oldPassword)) {
            throw new RuntimeException("原密码错误");
        }

        // 更新密码
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setPassword(newPassword);

        return userMapper.updateById(updateUser) > 0;
    }

    /**
     * 3. 修改用户信息（只能修改昵称）
     */
    public boolean updateUserInfo(Long userId, String nickname) {
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }

        // 检查用户是否存在
        User existUser = userMapper.selectById(userId);
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 更新昵称
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setNickname(nickname);

        return userMapper.updateById(updateUser) > 0;
    }

    /**
     * 4. 分页查询用户列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param keyword 关键词（用户名或昵称）
     * @return 分页结果
     */
    public IPage<User> getUserList(Integer pageNum, Integer pageSize, String keyword) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();

        // 条件查询：用户名或昵称包含关键词
        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(User::getUsername, keyword)
                    .or()
                    .like(User::getNickname, keyword);
        }

        // 按ID倒序
        queryWrapper.orderByDesc(User::getId);

        return userMapper.selectPage(page, queryWrapper);
    }

    /**
     * 根据ID获取用户
     */
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    /**
     * 删除用户
     */
    public boolean deleteUser(Long id) {
        return userMapper.deleteById(id) > 0;
    }

    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() {
        return userMapper.selectList(null);
    }

    /**
     * 根据用户名查询用户
     */
    public User getUserByUsername(String username) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
        );
    }

    /**
     * 10. 更新用户角色（新增方法）
     */
    public boolean updateUserRole(Long userId, String role) {
        // 检查用户是否存在
        User existUser = userMapper.selectById(userId);
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 更新角色
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setRole(role);

        return userMapper.updateById(updateUser) > 0;
    }

    /**
     * 11. 根据角色获取用户列表（新增方法）
     */
    public List<User> getUsersByRole(String role) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getRole, role);
        return userMapper.selectList(queryWrapper);
    }

    /**
     * 12. 更新用户状态（新增方法）
     */
    public boolean updateUserStatus(Long userId, Boolean enabled) {
        // 检查用户是否存在
        User existUser = userMapper.selectById(userId);
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 这里假设有 status 字段，你需要先在数据库添加
        // User updateUser = new User();
        // updateUser.setId(userId);
        // updateUser.setStatus(enabled ? 1 : 0);
        // return userMapper.updateById(updateUser) > 0;

        // 暂时返回成功，等你添加了 status 字段再实现
        return true;
    }

    /**
     * 13. 重置用户密码为默认（新增方法）
     */
    public boolean resetPassword(Long userId) {
        // 检查用户是否存在
        User existUser = userMapper.selectById(userId);
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 重置密码为 123456
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setPassword("123456");

        return userMapper.updateById(updateUser) > 0;
    }

    /**
     * 14. 多条件搜索用户（新增方法）
     */
    public List<User> searchUsers(String username, String nickname, String role) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(username)) {
            queryWrapper.like(User::getUsername, username);
        }
        if (StringUtils.hasText(nickname)) {
            queryWrapper.like(User::getNickname, nickname);
        }
        if (StringUtils.hasText(role)) {
            queryWrapper.eq(User::getRole, role);
        }

        return userMapper.selectList(queryWrapper);
    }

    /**
     * 15. 统计各角色用户数量（新增方法）
     */
    public long countUsersByRole(String role) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getRole, role);
        return userMapper.selectCount(queryWrapper);
    }

    /**
     * 16. 修改用户信息（包括昵称和角色，管理员专用）
     */
    public boolean updateUser(User user) {
        // 检查用户是否存在
        User existUser = userMapper.selectById(user.getId());
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 只更新非空字段
        return userMapper.updateById(user) > 0;
    }

    /**
     * 17. 批量删除用户（新增方法）
     */
    public boolean batchDeleteUsers(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            throw new RuntimeException("用户ID列表不能为空");
        }

        return userMapper.deleteBatchIds(userIds) > 0;
    }

    /**
     * 18. 检查邮箱是否已存在（如果将来添加邮箱字段）
     */
    public boolean checkEmailExists(String email) {
        // 如果将来添加邮箱字段，可以这样实现
        // LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        // queryWrapper.eq(User::getEmail, email);
        // return userMapper.selectCount(queryWrapper) > 0;

        return false; // 暂时返回 false
    }

    /**
     * 19. 根据昵称模糊查询用户（新增方法）
     */
    public List<User> searchUsersByNickname(String nickname) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(User::getNickname, nickname);
        return userMapper.selectList(queryWrapper);
    }

    /**
     * 20. 获取用户总数（新增方法）
     */
    public long getTotalUserCount() {
        return userMapper.selectCount(null);
    }
}