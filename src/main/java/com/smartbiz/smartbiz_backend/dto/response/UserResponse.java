package com.smartbiz.smartbiz_backend.dto.response;

import com.smartbiz.smartbiz_backend.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private UserRole role;
    private Long businessId;
    private String businessName;
    private LocalDateTime createdAt;
}
