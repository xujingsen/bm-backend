package com.zhaosheng.recruitment.user;

import javax.validation.constraints.NotNull;

public class EmployeeStatusRequest {

    @NotNull(message = "请选择账号状态")
    private Boolean enabled;

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
