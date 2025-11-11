package com.usercenter.model.domain.request;

import lombok.Data;

import java.io.Serial;

@Data
public class UserLoginRequest {
    private String userName;
    private String userPassword;
}
