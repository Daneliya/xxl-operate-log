package com.xxl.operate.log.controller;

import com.xxl.operate.log.annotation.OperateLog;
import com.xxl.operate.log.entity.User;
import com.xxl.operate.log.enums.BusinessType;
import com.xxl.operate.log.service.UserService;
import com.xxl.operate.log.util.UserContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志测试控制器
 *
 * @author xxl
 * @date 2026/1/13 17:17
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 新增用户
     */
    @PostMapping("/saveUser")
    @OperateLog(
            type = "用户管理",
            subType = "创建用户",
            operationType = BusinessType.INSERT,
//            success = "创建用户信息，用户ID：#{user.userId}，用户名：#{user.name}，年龄：#{user.age}",
            success = "创建用户信息，用户ID：{{#username}}，用户名：{{#username}}，年龄：{{#age}}",
            fail = "创建失败",
            recordParams = true,
            recordResult = true
    )
    public Map<String, Object> saveUser(@RequestParam String username, @RequestParam Integer age) {

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("msg", "success");
        result.put("data", "用户创建成功：" + username);
        return result;
    }

    /**
     * 测试接口：修改用户信息
     * 模拟登录用户：ThreadLocal设置操作人
     */
    @OperateLog(
            type = "用户管理",
            subType = "编辑用户",
            operationType = BusinessType.UPDATE,
            success = "编辑用户信息，用户ID：{{#user.userId}}，用户名：{{#user.username}}，年龄：{{#user.age}}",
            fail = "编辑失败",
            recordParams = true,
            recordResult = true
    )
    @PostMapping("/updateUser")
    public String updateUser(@RequestBody User user) {
        // 模拟登录：设置操作人上下文（真实场景从Token解析）
        UserContextHolder.UserInfo loginUser = new UserContextHolder.UserInfo();
        loginUser.setTenantId(99332);
        loginUser.setUserId(123);
        loginUser.setUserName("系统管理员");
        UserContextHolder.setUser(loginUser);

        // 调用Service（核心日志注解在Service层）
        boolean result = userService.updateUser(user);

        // 清除上下文
        UserContextHolder.clear();
        return result ? "修改成功" : "修改失败";
    }

    /**
     * 测试异常场景
     */
    @DeleteMapping("/user/{id}")
    @OperateLog(
            type = "用户管理",
            operationType = BusinessType.DELETE,
            success = "删除用户",
            recordParams = true,
            ignoreException = false
    )
    public String deleteUser(@PathVariable Long id) {
        if (id <= 0) {
            throw new RuntimeException("用户ID不能为负数");
        }
        return "删除成功";
    }
}
