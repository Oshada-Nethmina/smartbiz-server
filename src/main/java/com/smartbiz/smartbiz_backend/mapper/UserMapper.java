package com.smartbiz.smartbiz_backend.mapper;

import com.smartbiz.smartbiz_backend.dto.response.UserResponse;
import com.smartbiz.smartbiz_backend.entity.Admin;
import com.smartbiz.smartbiz_backend.entity.Business;
import com.smartbiz.smartbiz_backend.entity.User;
import com.smartbiz.smartbiz_backend.enums.UserRole;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        Business business = user.getBusiness();
        return UserResponse.builder()
                .id(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .businessId(business != null ? business.getBusinessId() : null)
                .businessName(business != null ? business.getName() : null)
                .createdAt(user.getCreatedAt())
                .build();
    }

    public UserResponse toResponse(Admin admin) {
        return UserResponse.builder()
                .id(admin.getAdminId())
                .name(admin.getName())
                .email(admin.getEmail())
                .role(UserRole.ADMIN)
                .createdAt(admin.getCreatedAt())
                .build();
    }
}
