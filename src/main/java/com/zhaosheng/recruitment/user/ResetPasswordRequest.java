package com.zhaosheng.recruitment.user;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class ResetPasswordRequest {

    @NotBlank(message = "请输入新密码")
    @Size(min = 8, max = 32, message = "密码长度需为8-32位")
    private String password;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
