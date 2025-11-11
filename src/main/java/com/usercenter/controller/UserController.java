package com.usercenter.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.usercenter.common.BaseResponse;
import com.usercenter.model.domain.User;
import com.usercenter.model.domain.request.UserLoginRequest;
import com.usercenter.model.domain.request.UserRegisterRequest;
import com.usercenter.model.domain.request.UserUpdateRequest;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;
import com.usercenter.service.UserService;
import com.usercenter.constant.UserConstant;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.usercenter.constant.UserConstant.ADMIN_ROLE;
import static com.usercenter.constant.UserConstant.USER_LOGIN_STATE;

@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {
    @Resource
    private UserService userService;

    /**
     * 用户注册接口
     */
    @PostMapping("/register")
    public BaseResponse<Long> userRegister(@RequestBody UserRegisterRequest userRegisterRequest) {
        if (userRegisterRequest == null) {
            return new BaseResponse<>(400, "请求参数为空");
        }
        String userName = userRegisterRequest.getUserName();
        String userPassword = userRegisterRequest.getUserPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        if (StringUtils.isAnyBlank(userName, userPassword, checkPassword)) {
            return new BaseResponse<>(400, "用户名、密码或确认密码不能为空");
        }
        long result = userService.userRegister(userName, userPassword, checkPassword);
        if (result <= 0) {
            String message = switch ((int) result) {
                case -1 -> "用户名长度不足4位或密码长度不足8位";
                case -2 -> "用户名包含特殊字符";
                case -3 -> "两次输入的密码不一致";
                case -4 -> "用户名已被注册";
                default -> "注册失败，请重试";
            };
            return new BaseResponse<>(500, message);
        }
        return new BaseResponse<>(result);
    }

    /**
     * 用户登录接口
     */
    @PostMapping("/login")
    public BaseResponse<User> userLogin(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        if (userLoginRequest == null) {
            return new BaseResponse<>(400, "请求参数为空");
        }
        String userName = userLoginRequest.getUserName();
        String userPassword = userLoginRequest.getUserPassword();
        if (StringUtils.isAnyBlank(userName, userPassword)) {
            return new BaseResponse<>(400, "用户名或密码不能为空");
        }
        User user = userService.userLogin(userName, userPassword, request);
        if (user == null) {
            return new BaseResponse<>(401, "用户名或密码错误");
        }
        return new BaseResponse<>(user);
    }

    /**
     * 用户搜索接口（仅管理员）
     */
    @GetMapping("/search")
    public BaseResponse<List<User>> searchUsers(String username, HttpServletRequest request) {
        if (!isAdmin(request)) {
            log.warn("非管理员尝试搜索用户，权限不足");
            return new BaseResponse<>(403, "权限不足，仅管理员可操作");
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(username)) {
            queryWrapper.like("username", username);
        }
        List<User> userList = userService.list(queryWrapper);
        // 脱敏处理
        List<User> safetyUserList = userList.stream()
                .map(userService::getSafetyUser)
                .collect(Collectors.toList());
        return new BaseResponse<>(safetyUserList);
    }

    /**
     * 用户删除接口（仅管理员）
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteUser(@RequestBody Long id, HttpServletRequest request) {
        if (!isAdmin(request)) {
            log.warn("非管理员尝试删除用户，权限不足");
            return new BaseResponse<>(403, "权限不足，仅管理员可操作");
        }
        if (id == null || id <= 0) {
            return new BaseResponse<>(400, "用户ID无效");
        }
        boolean result = userService.removeById(id);
        return result ? new BaseResponse<>(true) : new BaseResponse<>(500, "删除失败");
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/current")
    public BaseResponse<User> getLoginUser(HttpServletRequest request) {
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null) {
            return new BaseResponse<>(401, "用户未登录");
        }
        long userId = currentUser.getId();
        User user = userService.getById(userId);
        if (user == null) {
            return new BaseResponse<>(404, "用户不存在");
        }
        User safetyUser = userService.getSafetyUser(user);
        return new BaseResponse<>(safetyUser);
    }

    /**
     * 用户登出接口
     */
    @PostMapping("/logout")
    public BaseResponse<Boolean> userLogout(HttpServletRequest request) {
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return new BaseResponse<>(true);
    }

    /**
     * 更新用户信息接口
     */
    @PostMapping("/update")
    public BaseResponse<Boolean> updateUser(@RequestBody UserUpdateRequest userUpdateRequest, HttpServletRequest request) {
        if (userUpdateRequest == null) {
            return new BaseResponse<>(400, "请求参数为空");
        }
        boolean result = userService.updateUser(userUpdateRequest, request);
        return result ? new BaseResponse<>(true) : new BaseResponse<>(500, "更新失败");
    }

    /**
     * 校验是否为管理员
     */
    private boolean isAdmin(HttpServletRequest request) {
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User user = (User) userObj;
        return user != null && user.getUserRole() == ADMIN_ROLE;
    }
}