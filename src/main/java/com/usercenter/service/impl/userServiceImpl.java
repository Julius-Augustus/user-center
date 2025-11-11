package com.usercenter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.usercenter.model.domain.User;
import com.usercenter.model.domain.request.UserUpdateRequest;
import com.usercenter.service.UserService;
import com.usercenter.mapper.userMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import static com.usercenter.constant.UserConstant.USER_LOGIN_STATE;

/**
* @author 123
* @description 针对表【user(用户表)】的数据库操作Service实现
* @createDate 2025-10-18 15:08:13
*/

@Service
@Slf4j
public class userServiceImpl extends ServiceImpl<userMapper, User>
    implements UserService {
    private static final String SALT = "salt";//盐值,用于加密
    //用户登录态键

    @Resource
    private userMapper userMapper;

    @Override
    public long userRegister(String userName, String userPassword, String checkPassword) {
        // 1. 校验
        if (userName == null || userName.length() < 4) {
            return -1; // 用户名过短
        }
        if (userPassword == null || userPassword.length() < 8 || checkPassword == null || checkPassword.length() < 8) {
            return -1; // 密码过短
        }
        if (!userPassword.equals(checkPassword)) {
            return -1; // 两次密码不一致
        }
        // 校验用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userName", userName);
        long count = this.count(queryWrapper);
        if (count > 0) {
            return -1; // 用户名已存在
        }

        // 2. 密码加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes(StandardCharsets.UTF_8));

        // 3. 设置用户信息（包含本地头像路径）
        User user = new User();
        user.setUserName(userName);
        user.setUserPassword(encryptPassword);
        // 本地头像URL（Spring Boot会自动映射static目录，前端可直接访问）
        user.setAvatarUrl("/avatar/image.png");

        // 4. 保存用户
        boolean save = this.save(user);
        if (!save) {
            return -1; // 保存失败
        }
        return user.getId();
    }

    @Override
    public User userLogin(String userName, String userPassword, HttpServletRequest request) {
        //1. 校验
        if  (StringUtils.isAnyBlank(userName, userPassword) ){
            return null;
        }
        if (userName.length() < 4){
            return null;
        }
        if (userPassword.length() < 8 ){
            return null;
        }
        //校验账户不能包含特殊字符
        String ACCOUNT_PATTERN = "^[a-zA-Z0-9_]{4,20}$";
        Pattern pattern = Pattern.compile(ACCOUNT_PATTERN); // 先编译为Pattern对象
        if (!pattern.matcher(userName).matches()) {
            return null;
        }
        //加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
        //2.查询用户是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userName", userName);
        queryWrapper.eq("password", encryptPassword);//用encryptPassword加密后的密码
        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            log.info("用户用户名或密码错误");
            return null;
        }
        //3.用户脱敏
        User safetyUser = getSafetyUser(user);


        //4.记录用户登录态
        request.getSession().setAttribute(USER_LOGIN_STATE, safetyUser);

        return safetyUser;
    }

    /**
     * 用户脱敏
     * @param originUser
     * @return
     */
    @Override
    public User getSafetyUser(User originUser) {
        if(originUser==null){
            return null;
        }
        User safetyUser = new User();
        safetyUser.setId(originUser.getId());
        safetyUser.setUserName(originUser.getUserName());
        safetyUser.setAvatarUrl(originUser.getAvatarUrl());
        safetyUser.setGender(originUser.getGender());
        safetyUser.setPhone(originUser.getPhone());
        safetyUser.setEmail(originUser.getEmail());
        safetyUser.setIsValid(0);
        safetyUser.setUserRole(originUser.getUserRole());
        safetyUser.setCreateTime(originUser.getCreateTime());
        safetyUser.setUpdateTime(originUser.getUpdateTime());

        return safetyUser;
    }

    /**
     *
     * @param userUpdateRequest 待更新的用户信息
     * @param request 用于获取当前登录用户
     * @return
     */
    @Override
    public boolean updateUser(UserUpdateRequest userUpdateRequest, HttpServletRequest request) {
        // 1. 获取当前登录用户（从session中）
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null) {
            log.error("用户未登录，无法修改信息");
            return false;
        }
        Long userId = currentUser.getId();

        // 2. 校验并处理参数（仅更新非空字段）
        User updateUser = new User();
        updateUser.setId(userId); // 固定为当前登录用户ID，防止越权

        if (StringUtils.isNotBlank(userUpdateRequest.getUserName())) {
            // 校验用户名长度（4-20位）
            if (userUpdateRequest.getUserName().length() < 4 || userUpdateRequest.getUserName().length() > 20) {
                log.error("用户名长度不符合要求");
                return false;
            }
            updateUser.setUserName(userUpdateRequest.getUserName());
        }

        if (StringUtils.isNotBlank(userUpdateRequest.getAvatarUrl())) {
            updateUser.setAvatarUrl(userUpdateRequest.getAvatarUrl());
        }

        if (userUpdateRequest.getGender() != null) {
            // 校验性别（0-未知，1-男，2-女）
            if (userUpdateRequest.getGender() < 0 || userUpdateRequest.getGender() > 2) {
                log.error("性别参数无效");
                return false;
            }
            updateUser.setGender(userUpdateRequest.getGender());
        }

        if (StringUtils.isNotBlank(userUpdateRequest.getPhone())) {
            // 简单校验手机号格式（11位数字）
            String phonePattern = "^1[3-9]\\d{9}$";
            if (!Pattern.matches(phonePattern, userUpdateRequest.getPhone())) {
                log.error("手机号格式错误");
                return false;
            }
            updateUser.setPhone(userUpdateRequest.getPhone());
        }

        if (StringUtils.isNotBlank(userUpdateRequest.getEmail())) {
            // 简单校验邮箱格式
            String emailPattern = "^[a-zA-Z0-9_.-]+@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z0-9]{2,6}$";
            if (!Pattern.matches(emailPattern, userUpdateRequest.getEmail())) {
                log.error("邮箱格式错误");
                return false;
            }
            updateUser.setEmail(userUpdateRequest.getEmail());
        }

        // 3. 更新数据库（只更新非空字段）
        return this.updateById(updateUser);
    }
}




