// com/usercenter/model/domain/request/UserUpdateRequest.java
package com.usercenter.model.domain.request;

import lombok.Data;
import java.io.Serializable;

@Data
public class UserUpdateRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    // 可选修改的字段：昵称、头像、性别、电话、邮箱
    private String userName;
    private String avatarUrl;
    private Integer gender;
    private String phone;
    private String email;
}