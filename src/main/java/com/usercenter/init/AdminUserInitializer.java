package com.usercenter.init;

import com.usercenter.model.domain.User;
import com.usercenter.service.UserService;
import com.usercenter.constant.UserConstant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired; // 修改点1

@Component
public class AdminUserInitializer implements CommandLineRunner {

    @Autowired // 修改点2
    private UserService userService;

    // 管理员默认账号（可自定义）
    private static final String ADMIN_USERNAME = "admin";
    // 管理员默认密码（明文，会被加密存储）
    private static final String ADMIN_PASSWORD = "Admin123456";
    // 盐值（必须与 userServiceImpl 中的 SALT 一致）
    private static final String SALT = "salt";

    @Override
    public void run(String... args) throws Exception {
        // 检查管理员是否已存在
        User admin = userService.lambdaQuery()
                .eq(User::getUserName, ADMIN_USERNAME)
                .one();

        if (admin == null) {
            // 新建管理员用户
            User newAdmin = new User();
            newAdmin.setUserName(ADMIN_USERNAME);
            // 密码加密（与注册逻辑一致）
            String encryptPassword = DigestUtils.md5DigestAsHex((SALT + ADMIN_PASSWORD).getBytes());
            newAdmin.setUserPassword(encryptPassword);
            // 设置为管理员角色（1 是管理员，0 是普通用户）
            newAdmin.setUserRole(UserConstant.ADMIN_ROLE);
            // 其他默认值（如有效状态）
            newAdmin.setIsValid(1);

            // 保存到数据库
            userService.save(newAdmin);
            System.out.println("管理员用户创建成功，用户名：" + ADMIN_USERNAME + "，密码：" + ADMIN_PASSWORD);
        } else {
            System.out.println("管理员用户已存在");
        }
    }
}
