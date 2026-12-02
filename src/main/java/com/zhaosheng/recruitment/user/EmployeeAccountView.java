package com.zhaosheng.recruitment.user;

import java.time.LocalDateTime;

public class EmployeeAccountView {

    private final Long id;
    private final String username;
    private final String displayName;
    private final String role;
    private final Boolean enabled;
    private final LocalDateTime createdAt;

    public EmployeeAccountView(Long id,
                               String username,
                               String displayName,
                               String role,
                               Boolean enabled,
                               LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.role = role;
        this.enabled = enabled;
        this.createdAt = createdAt;
    }

    public static EmployeeAccountView from(SysUser user) {
        return new EmployeeAccountView(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getRole(),
                user.getEnabled(),
                user.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getRole() {
        return role;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
