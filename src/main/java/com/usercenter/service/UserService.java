package com.usercenter.service;

import com.usercenter.model.domain.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.usercenter.model.domain.request.UserUpdateRequest;
import jakarta.servlet.http.HttpServletRequest;

/**
* @author 123
* @description 针对表【user(用户表)】的数据库操作Service
* @createDate 2025-10-18 15:08:13
*/
public interface UserService extends IService<User> {



    /**
     *用户注册
     * @param userName
     * @param userPassword
     * @param checkPassword
     * @return
     */
    long userRegister(String userName, String userPassword, String checkPassword);

    /**
     * 用户登录
     * @param userName
     * @param userPassword
     * @return
     */
    User userLogin(String userName, String userPassword, HttpServletRequest request);

    User getSafetyUser(User originUser);

    /**
     * 更新用户信息
     * @param userUpdateRequest 待更新的用户信息
     * @param request 用于获取当前登录用户
     * @return 是否更新成功
     */
    boolean updateUser(UserUpdateRequest userUpdateRequest, HttpServletRequest request);

}
