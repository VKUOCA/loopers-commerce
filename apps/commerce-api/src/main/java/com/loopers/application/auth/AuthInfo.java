package com.loopers.application.auth;

import com.loopers.domain.user.UserModel;
import com.loopers.support.time.Times;

/** API 명칭 companyId / companyName = user.id / user.name */
public record AuthInfo(Long companyId, String email, String companyName, String createdAt) {
    public static AuthInfo from(UserModel user) {
        return new AuthInfo(user.getId(), user.getEmail(), user.getName(), Times.iso(user.getCreatedAt()));
    }
}
