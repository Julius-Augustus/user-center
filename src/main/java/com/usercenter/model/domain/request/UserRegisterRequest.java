package com.usercenter.model.domain.request;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
@Data
public class UserRegisterRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = -577989225254320385L;
    private String userName;
    private String userPassword;
    private String checkPassword;
}
