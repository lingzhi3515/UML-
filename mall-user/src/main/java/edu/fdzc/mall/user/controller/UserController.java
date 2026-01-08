package edu.fdzc.mall.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import edu.fdzc.common.annotation.RequiresRole;
import edu.fdzc.common.constants.RoleConstants;
import edu.fdzc.common.entity.Result;
import edu.fdzc.mall.user.entity.User;
import edu.fdzc.mall.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 1. 用户登录（公开接口）
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestParam String username,
                                             @RequestParam String password,
                                             HttpSession session) {
        try {
            User user = userService.login(username, password);
            if (user == null) {
                return Result.error("用户名或密码错误");
            }

            // 将用户信息存入session
            session.setAttribute("currentUser", user);

            // 返回用户信息和token（简单版）
            Map<String, Object> result = new HashMap<>();
            result.put("user", user);
            result.put("token", "Bearer " + session.getId());

            return Result.success(result);
        } catch (Exception e) {
            return Result.error("登录失败: " + e.getMessage());
        }
    }

    /**
     * 2. 用户注册（公开接口）
     */
    @PostMapping("/register")
    public Result<Boolean> register(@RequestBody User user) {
        try {
            // 验证必要字段
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                return Result.error("密码不能为空");
            }

            // 设置默认角色为普通用户
            user.setRole(RoleConstants.USER);

            boolean success = userService.addUser(user);
            return success ? Result.success() : Result.error("注册失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("注册失败: " + e.getMessage());
        }
    }

    /**
     * 3. 商家注册（公开接口）
     */
    @PostMapping("/register/merchant")
    public Result<Boolean> registerMerchant(@RequestBody User user) {
        try {
            // 验证必要字段
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                return Result.error("密码不能为空");
            }

            // 设置角色为商家（需要审核）
            user.setRole(RoleConstants.MERCHANT);

            boolean success = userService.addUser(user);
            return success ? Result.success() : Result.error("商家注册失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("商家注册失败: " + e.getMessage());
        }
    }

    /**
     * 4. 新增用户（管理员专用）
     */
    @PostMapping("/add")
    @RequiresRole(RoleConstants.ADMIN)
    public Result<Boolean> addUser(@RequestBody User user, HttpSession session) {
        try {
            // 权限验证：只有管理员能添加用户
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null || !RoleConstants.ADMIN.equals(currentUser.getRole())) {
                return Result.error("权限不足");
            }

            // 验证必要字段
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                return Result.error("密码不能为空");
            }

            // 如果没指定角色，默认普通用户
            if (user.getRole() == null) {
                user.setRole(RoleConstants.USER);
            }

            boolean success = userService.addUser(user);
            return success ? Result.success() : Result.error("新增失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("新增失败: " + e.getMessage());
        }
    }

    /**
     * 5. 修改密码（用户只能修改自己的密码）
     */
    @PutMapping("/password")
    public Result<Boolean> updatePassword(@RequestParam Long userId,
                                          @RequestParam String oldPassword,
                                          @RequestParam String newPassword,
                                          HttpSession session) {
        try {
            // 权限验证
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error("用户未登录");
            }

            // 如果不是管理员，只能修改自己的密码
            if (!RoleConstants.ADMIN.equals(currentUser.getRole())
                    && !currentUser.getId().equals(userId)) {
                return Result.error("只能修改自己的密码");
            }

            // 验证参数
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return Result.error("新密码不能为空");
            }
            if (newPassword.length() < 6) {
                return Result.error("密码长度不能少于6位");
            }

            boolean success = userService.updatePassword(userId, oldPassword, newPassword);
            return success ? Result.success() : Result.error("密码修改失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("密码修改失败: " + e.getMessage());
        }
    }

    /**
     * 6. 修改用户信息（用户只能修改自己的信息，管理员可以修改任何人）
     */
    @PutMapping("/update")
    public Result<Boolean> updateUserInfo(@RequestParam Long userId,
                                          @RequestParam String nickname,
                                          HttpSession session) {
        try {
            // 权限验证
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error("用户未登录");
            }

            // 如果不是管理员，只能修改自己的信息
            if (!RoleConstants.ADMIN.equals(currentUser.getRole())
                    && !currentUser.getId().equals(userId)) {
                return Result.error("只能修改自己的信息");
            }

            if (nickname == null || nickname.trim().isEmpty()) {
                return Result.error("昵称不能为空");
            }

            boolean success = userService.updateUserInfo(userId, nickname);
            return success ? Result.success() : Result.error("更新失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 7. 分页查询用户列表（管理员和商家可以查看）
     */
    @GetMapping("/list")
    @RequiresRole({RoleConstants.ADMIN, RoleConstants.MERCHANT})
    public Result<Map<String, Object>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            HttpSession session) {
        try {
            User currentUser = (User) session.getAttribute("currentUser");

            // 如果是商家，修改查询条件（只查询普通用户）
            if (RoleConstants.MERCHANT.equals(currentUser.getRole())) {
                // 这里可以根据需要调整查询逻辑
                keyword = keyword != null ? keyword : "";
            }

            IPage<User> page = userService.getUserList(pageNum, pageSize, keyword);

            Map<String, Object> result = new HashMap<>();
            result.put("list", page.getRecords());
            result.put("total", page.getTotal());
            result.put("pageNum", page.getCurrent());
            result.put("pageSize", page.getSize());
            result.put("pages", page.getPages());

            return Result.success(result);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 8. 根据ID获取用户信息（用户只能查看自己的信息，管理员可以查看所有人）
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id, HttpSession session) {
        try {
            // 权限验证
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                return Result.error("用户未登录");
            }

            // 如果不是管理员，只能查看自己的信息
            if (!RoleConstants.ADMIN.equals(currentUser.getRole())
                    && !currentUser.getId().equals(id)) {
                return Result.error("只能查看自己的信息");
            }

            User user = userService.getUserById(id);
            if (user == null) {
                return Result.error("用户不存在");
            }
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 9. 删除用户（只允许管理员操作）
     */
    @DeleteMapping("/{id}")
    @RequiresRole(RoleConstants.ADMIN)
    public Result<Boolean> deleteUser(@PathVariable Long id) {
        try {
            // 先检查用户是否存在
            User user = userService.getUserById(id);
            if (user == null) {
                return Result.error("用户不存在");
            }

            boolean success = userService.deleteUser(id);
            return success ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 10. 获取所有用户（不分页，只允许管理员操作）
     */
    @GetMapping("/all")
    @RequiresRole(RoleConstants.ADMIN)
    public Result<List<User>> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return Result.success(users);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 11. 检查用户名是否存在（公开接口）
     */
    @GetMapping("/checkUsername")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        try {
            User user = userService.getUserByUsername(username);
            return Result.success(user != null);
        } catch (Exception e) {
            return Result.error("检查失败: " + e.getMessage());
        }
    }

    /**
     * 12. 修改用户角色（管理员专用）
     */
    @PutMapping("/role")
    @RequiresRole(RoleConstants.ADMIN)
    public Result<Boolean> updateUserRole(@RequestParam Long userId,
                                          @RequestParam String role) {
        try {
            // 验证角色合法性
            if (!RoleConstants.ADMIN.equals(role)
                    && !RoleConstants.MERCHANT.equals(role)
                    && !RoleConstants.USER.equals(role)) {
                return Result.error("角色不合法");
            }

            boolean success = userService.updateUserRole(userId, role);
            return success ? Result.success() : Result.error("角色更新失败");
        } catch (Exception e) {
            return Result.error("角色更新失败: " + e.getMessage());
        }
    }

    /**
     * 13. 获取当前登录用户信息
     */
    @GetMapping("/current")
    public Result<User> getCurrentUser(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("用户未登录");
        }
        return Result.success(currentUser);
    }

    /**
     * 14. 退出登录
     */
    @PostMapping("/logout")
    public Result<Boolean> logout(HttpSession session) {
        session.removeAttribute("currentUser");
        session.invalidate();
        return Result.success();
    }

    /**
     * 15. 获取用户统计信息（管理员专用）
     */
    @GetMapping("/stats")
    @RequiresRole(RoleConstants.ADMIN)
    public Result<Map<String, Object>> getUserStats() {
        try {
            Map<String, Object> stats = new HashMap<>();

            // 统计各角色用户数量
            long totalUsers = userService.getAllUsers().size();
            long adminCount = userService.getUsersByRole(RoleConstants.ADMIN).size();
            long merchantCount = userService.getUsersByRole(RoleConstants.MERCHANT).size();
            long userCount = userService.getUsersByRole(RoleConstants.USER).size();

            stats.put("totalUsers", totalUsers);
            stats.put("adminCount", adminCount);
            stats.put("merchantCount", merchantCount);
            stats.put("userCount", userCount);

            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }

    /**
     * 16. 获取所有商家用户（公开接口，用于选择商家）
     */
    @GetMapping("/merchants")
    public Result<List<User>> getAllMerchants() {
        try {
            List<User> merchants = userService.getUsersByRole(RoleConstants.MERCHANT);
            return Result.success(merchants);
        } catch (Exception e) {
            return Result.error("查询失败: " + e.getMessage());
        }
    }
}