package com.zhaosheng.recruitment.user;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhaosheng.recruitment.common.BusinessException;
import com.zhaosheng.recruitment.common.PageResult;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
public class EmployeeAccountService {

    private static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public EmployeeAccountService(SysUserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResult<EmployeeAccountView> page(long current, long size, String keyword) {
        long safeCurrent = Math.max(current, 1);
        long safeSize = Math.min(Math.max(size, 1), 100);
        String search = StringUtils.isBlank(keyword) ? null : keyword.trim();

        IPage<SysUser> page = userMapper.selectPage(
                new Page<>(safeCurrent, safeSize),
                Wrappers.<SysUser>lambdaQuery()
                        .eq(SysUser::getRole, ROLE_EMPLOYEE)
                        .and(search != null, wrapper -> wrapper
                                .like(SysUser::getUsername, search)
                                .or()
                                .like(SysUser::getDisplayName, search))
                        .orderByDesc(SysUser::getCreatedAt)
                        .orderByDesc(SysUser::getId)
        );

        return new PageResult<>(
                page.getRecords().stream().map(EmployeeAccountView::from).collect(Collectors.toList()),
                page.getTotal(),
                page.getCurrent(),
                page.getSize(),
                page.getPages()
        );
    }

    @Transactional
    public EmployeeAccountView create(CreateEmployeeRequest request) {
        String username = request.getUsername().trim();
        boolean exists = userMapper.selectCount(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username)
        ) > 0;
        if (exists) {
            throw new BusinessException("该员工账号已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setDisplayName(request.getDisplayName().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(ROLE_EMPLOYEE);
        user.setEnabled(true);
        userMapper.insert(user);

        return EmployeeAccountView.from(findEmployee(user.getId()));
    }

    @Transactional
    public EmployeeAccountView updateDisplayName(Long id, UpdateEmployeeRequest request) {
        SysUser user = findEmployee(id);
        user.setDisplayName(request.getDisplayName().trim());
        userMapper.updateById(user);
        return EmployeeAccountView.from(user);
    }

    @Transactional
    public EmployeeAccountView updateStatus(Long id, boolean enabled) {
        SysUser user = findEmployee(id);
        user.setEnabled(enabled);
        userMapper.updateById(user);
        return EmployeeAccountView.from(user);
    }

    @Transactional
    public void resetPassword(Long id, ResetPasswordRequest request) {
        SysUser user = findEmployee(id);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userMapper.updateById(user);
    }

    private SysUser findEmployee(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null || !ROLE_EMPLOYEE.equals(user.getRole())) {
            throw new BusinessException(404, "员工账号不存在");
        }
        return user;
    }
}
