package com.zhaosheng.recruitment.user;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class CreateEmployeeRequest {

    @NotBlank(message = "请输入员工账号")
    @Pattern(regexp = "^[A-Za-z0-9_]{4,32}$", message = "账号需为4-32位字母、数字或下划线")
    private String username;

    @NotBlank(message = "请输入员工姓名")
    @Size(max = 50, message = "员工姓名不能超过50个字符")
    private String displayName;

    @NotBlank(message = "请输入初始密码")
    @Size(min = 8, max = 32, message = "密码长度需为8-32位")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
