package com.loopers.domain.user;

import com.loopers.domain.BaseEntity;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

/**
 * 기업 계정 (ERD: user, 기업당 계정 1개 MVP).
 * API 의 companyId / companyName 은 user.id / user.name 에 매핑한다.
 */
@Getter
@Entity
@Table(name = "user", uniqueConstraints = @UniqueConstraint(name = "uk_user_email", columnNames = "email"))
public class UserModel extends BaseEntity {

    /** 정규화(trim + 소문자)된 회사 이메일. 로그인 ID */
    @Column(nullable = false, length = 255)
    private String email;

    /** 표시용 기업명. 중복 허용 */
    @Column(nullable = false, length = 50)
    private String name;

    /** BCrypt 해시 */
    @Column(nullable = false, length = 255)
    private String pw;

    protected UserModel() {
    }

    public UserModel(String email, String name, String pwHash) {
        if (email == null || email.isBlank()) {
            throw new CoreException(ErrorType.INVALID_EMAIL_FORMAT);
        }
        if (name == null || name.isBlank() || name.length() > 50) {
            throw new CoreException(ErrorType.BAD_REQUEST, "기업명은 1~50자로 입력해 주세요.");
        }
        this.email = email;
        this.name = name.trim();
        this.pw = pwHash;
    }
}
