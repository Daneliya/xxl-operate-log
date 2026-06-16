package com.xxl.operate.log.controller;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.starter.annotation.LogRecord;
import com.xxl.operate.log.entity.User;
import com.xxl.operate.log.exception.ErrorCode;
import com.xxl.operate.log.exception.ThrowUtils;
import com.xxl.operate.log.result.BaseResponse;
import com.xxl.operate.log.result.ResultUtils;
import com.xxl.operate.log.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 *
 * @author xxl
 * @date 2026/1/14 11:45
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取用户列表
     *
     * @param page 页码
     * @param size 每页条数
     * @return 用户列表
     */
    @GetMapping("/list")
    public BaseResponse<?> list(@RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size) {
        Page<User> userPage = new Page<>(page, size);
        Page<User> result = userService.page(userPage);
        return ResultUtils.success(result);
    }

    /**
     * 根据ID获取用户
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/{userId}")
    public BaseResponse<?> getById(@PathVariable Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return ResultUtils.error(ErrorCode.NOT_FOUND_ERROR);
        }
        return ResultUtils.success(user);
    }

    /**
     * 新增用户
     *
     * @param user 用户信息
     * @return 新增结果
     */
    @LogRecord(
            type = "user",
            bizNo = "{{#user.userId}}",
            operator = "{{#loginUserName}}",
            success = "{{#loginUserName}}创建了名称为「{{#user.userName}}」的用户",
            fail = "创建失败，失败原因：「{{#_errorMsg}}」",
            extra = "{{#user.toString()}}"
    )
    @PostMapping
    public BaseResponse<?> save(@RequestBody User user) {
        ThrowUtils.throwIf(ObjectUtil.isEmpty(user.getUserName()), ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(ObjectUtil.isEmpty(user.getPhone()), ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(ObjectUtil.isEmpty(user.getAge()), ErrorCode.PARAMS_ERROR);

        // 当前登录人，生产环境从缓存获取
        LogRecordContext.putVariable("loginUserId", "123456");
        LogRecordContext.putVariable("loginUserName", "管理员");

        boolean saved = userService.save(user);
        if (saved) {
            return ResultUtils.success(user);
        }
        return ResultUtils.error(ErrorCode.OPERATION_ERROR);
    }

    /**
     * 更新用户
     *
     * @param user 用户信息
     * @return 更新结果
     */
    @LogRecord(
            type = "user",
            bizNo = "{{#user.userId}}",
            operator = "{{#loginUserName}}",
            success = "{{#loginUserName}}将信息「{{#oldUser.userName}},{{#oldUser.age}},{{#oldUser.phone}}」更改为「{{#user.userName}},{{#user.age}},{{#user.phone}}」",
            fail = "更新失败，失败原因：「{{#_errorMsg}}」",
            extra = "{{#user.toString()}}"
    )
    @PutMapping
    public BaseResponse<?> update(@RequestBody User user) {
        ThrowUtils.throwIf(ObjectUtil.isEmpty(user.getUserId()), ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(ObjectUtil.isEmpty(user.getUserName()), ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(ObjectUtil.isEmpty(user.getPhone()), ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(ObjectUtil.isEmpty(user.getAge()), ErrorCode.PARAMS_ERROR);

        // 当前登录人，生产环境从缓存获取
        LogRecordContext.putVariable("loginUserId", "123456");
        LogRecordContext.putVariable("loginUserName", "管理员");

        // 用户原始信息
        User oldUser = userService.getById(user.getUserId());
        LogRecordContext.putVariable("oldUser", oldUser);

        boolean updated = userService.updateById(user);
        if (updated) {
            return ResultUtils.success(user);
        }
        return ResultUtils.error(ErrorCode.OPERATION_ERROR);
    }

    /**
     * 删除用户
     *
     * @param userId 用户ID
     * @return 删除结果
     */
    @LogRecord(
            type = "user",
            bizNo = "{{#userId}}",
            operator = "{{#loginUserName}}",
            success = "{{#loginUserName}}删除了用户「{{#oldUser.userName}}」",
            fail = "删除失败，失败原因：「{{#_errorMsg}}」",
            extra = "{{#userId}}"
    )
    @DeleteMapping("/{userId}")
    public BaseResponse<?> delete(@PathVariable Long userId) {
        ThrowUtils.throwIf(ObjectUtil.isEmpty(userId), ErrorCode.PARAMS_ERROR);
        // 当前登录人，生产环境从缓存获取
        LogRecordContext.putVariable("loginUserId", "123456");
        LogRecordContext.putVariable("loginUserName", "管理员");
        // 用户原始信息
        User oldUser = userService.getById(userId);
        ThrowUtils.throwIf(ObjectUtil.isEmpty(oldUser), ErrorCode.NOT_FOUND_ERROR);
        LogRecordContext.putVariable("oldUser", oldUser);

        boolean deleted = userService.removeById(userId);
        if (deleted) {
            return ResultUtils.success(ErrorCode.SUCCESS);
        }
        return ResultUtils.error(ErrorCode.OPERATION_ERROR);
    }

    /**
     * 根据名称搜索用户
     *
     * @param userName 用户名称
     * @return 用户列表
     */
    @GetMapping("/search")
    public BaseResponse<?> search(@RequestParam String userName) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("user_name", userName);
        List<User> userList = userService.list(queryWrapper);
        return ResultUtils.success(userList);
    }
}
