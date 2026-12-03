package com.loopers.interfaces.api.auth;

import com.loopers.application.auth.AuthInfo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthV1Dto {

    /** 501 — acceptedTermsVersion 은 MVP 에서 받지 않음 */
    public record SignupRequest(
        @NotBlank(message = "회사 이메일을 입력해 주세요.") @Size(max = 255) String email,
        @NotBlank(message = "기업명을 입력해 주세요.") @Size(max = 50, message = "기업명은 50자 이하로 입력해 주세요.") String companyName,
        @NotBlank(message = "비밀번호를 입력해 주세요.") String password,
        @NotBlank(message = "비밀번호 확인을 입력해 주세요.") String passwordConfirm
    ) {
    }

    public record LoginRequest(
        @NotBlank(message = "회사 이메일을 입력해 주세요.") String email,
        @NotBlank(message = "비밀번호를 입력해 주세요.") String password
    ) {
    }

    public record SignupResponse(Long companyId, String email, String companyName, String createdAt) {
        public static SignupResponse from(AuthInfo info) {
            return new SignupResponse(info.companyId(), info.email(), info.companyName(), info.createdAt());
        }
    }

    public record LoginResponse(Long companyId, String email, String companyName, boolean authenticated) {
        public static LoginResponse from(AuthInfo info) {
            return new LoginResponse(info.companyId(), info.email(), info.companyName(), true);
        }
    }

    public record MeResponse(Long companyId, String email, String companyName) {
        public static MeResponse from(AuthInfo info) {
            return new MeResponse(info.companyId(), info.email(), info.companyName());
        }
    }
}
