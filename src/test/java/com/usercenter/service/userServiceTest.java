package com.usercenter.service;
import java.time.LocalDateTime;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.usercenter.service.UserService;
import com.usercenter.model.domain.User;
@SpringBootTest
class userServiceTest {
    @Resource
    private UserService userService;
    @Test
    void testAddUser() {

        User user = new User();
        user.setId(0L);
        user.setUserName("123");
        user.setAvatarUrl("123");
        user.setGender(0);
        user.setUserPassword("123456");
        user.setPhone("123");
        user.setEmail("123");
        user.setIsValid(0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setIsDelete(0);

        boolean result = userService.save(user);
        System.out.println(user.getId());
        Assertions.assertTrue(result);


    }

    @Test
    void register() {
        String userAccount = "123";
        String userPassword="";
        String checkPassword="123456";
        long result = userService.userRegister("123","123","123");
        Assertions.assertEquals(-1,result);
    }
}