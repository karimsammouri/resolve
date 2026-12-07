package com.karimsammouri.resolve.controller;

import com.karimsammouri.resolve.dto.request.CreateUserRequest;
import com.karimsammouri.resolve.dto.request.UpdateUserRequest;
import com.karimsammouri.resolve.dto.response.ViewUserResponse;
import com.karimsammouri.resolve.security.ResolveUserDetails;
import com.karimsammouri.resolve.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminUserController {
    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public ViewUserResponse createUser(@AuthenticationPrincipal ResolveUserDetails principal,
                                       @Valid @RequestBody CreateUserRequest request) {
        return adminUserService.createUser(principal.getOrganizationId(), request);
    }

    @GetMapping("/users")
    public Page<ViewUserResponse> viewUsers(@AuthenticationPrincipal ResolveUserDetails principal,
                                            @PageableDefault(
                                                    size = 20,
                                                    sort = {"name", "id"},
                                                    direction = Sort.Direction.ASC) Pageable pageable) {
        return adminUserService.viewUsers(principal.getOrganizationId(), pageable);
    }

    @PatchMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateUser(@PathVariable Long userId,
                           @AuthenticationPrincipal ResolveUserDetails principal,
                           @Valid @RequestBody UpdateUserRequest request) {
        adminUserService.updateUser(userId, principal.getId(), principal.getOrganizationId(), request);
    }
}
