package com.zhaosheng.recruitment.user;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class UpdateEmployeeRequest {

    @NotBlank(message = "请输入员工姓名")
    @Size(max = 50, message = "员工姓名不能超过50个字符")
    private String displayName;

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
