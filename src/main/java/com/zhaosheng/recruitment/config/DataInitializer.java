package com.zhaosheng.recruitment.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhaosheng.recruitment.user.SysUser;
import com.zhaosheng.recruitment.user.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(SysUserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        createIfMissing("admin", "Admin@123", "招生主管", "ADMIN");
        createIfMissing("employee", "Employee@123", "招生员工", "EMPLOYEE");
        log.info("Default accounts are ready. Change their passwords before production deployment.");
    }

    private void createIfMissing(String username, String password, String displayName, String role) {
        Long count = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
        if (count != null && count > 0) {
            return;
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setDisplayName(displayName);
        user.setRole(role);
        user.setEnabled(true);
        userMapper.insert(user);
    }
}

