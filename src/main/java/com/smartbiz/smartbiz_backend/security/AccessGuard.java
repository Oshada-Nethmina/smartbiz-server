package com.smartbiz.smartbiz_backend.security;

import com.smartbiz.smartbiz_backend.entity.Business;
import com.smartbiz.smartbiz_backend.entity.User;
import com.smartbiz.smartbiz_backend.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Keeps each business's data visible only to its own users (and to admins). */
@Component
@RequiredArgsConstructor
public class AccessGuard {

    private final UserRepo userRepo;

    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    public Optional<User> currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? Optional.empty() : userRepo.findByEmail(auth.getName());
    }

    public Long currentBusinessId() {
        return currentUser()
                .map(User::getBusiness)
                .map(Business::getBusinessId)
                .orElseThrow(() -> new AccessDeniedException("Your account is not linked to a business"));
    }

    public void requireBusiness(Long businessId) {
        if (isAdmin()) return;
        if (businessId == null || !businessId.equals(currentBusinessId())) {
            throw new AccessDeniedException("You do not have access to this business's data");
        }
    }

    public void requireBusiness(Business business) {
        requireBusiness(business != null ? business.getBusinessId() : null);
    }
}
