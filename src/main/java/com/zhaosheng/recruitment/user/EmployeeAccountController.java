package com.zhaosheng.recruitment.user;

import com.zhaosheng.recruitment.common.ApiResponse;
import com.zhaosheng.recruitment.common.PageResult;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class EmployeeAccountController {

    private final EmployeeAccountService employeeAccountService;

    public EmployeeAccountController(EmployeeAccountService employeeAccountService) {
        this.employeeAccountService = employeeAccountService;
    }

    @GetMapping
    public ApiResponse<PageResult<EmployeeAccountView>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(employeeAccountService.page(current, size, keyword));
    }

    @PostMapping
    public ApiResponse<EmployeeAccountView> create(@Valid @RequestBody CreateEmployeeRequest request) {
        return ApiResponse.success(employeeAccountService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<EmployeeAccountView> updateDisplayName(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEmployeeRequest request) {
        return ApiResponse.success(employeeAccountService.updateDisplayName(id, request));
    }

    @PutMapping("/{id}/status")
    public ApiResponse<EmployeeAccountView> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeStatusRequest request) {
        return ApiResponse.success(employeeAccountService.updateStatus(id, request.getEnabled()));
    }

    @PutMapping("/{id}/password")
    public ApiResponse<Void> resetPassword(
            @PathVariable Long id,
            @Valid @RequestBody ResetPasswordRequest request) {
        employeeAccountService.resetPassword(id, request);
        return ApiResponse.success();
    }
}
