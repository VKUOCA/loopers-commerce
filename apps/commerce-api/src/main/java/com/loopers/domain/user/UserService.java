package com.loopers.domain.user;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.regex.Pattern;

@RequiredArgsConstructor
@Component
public class UserService {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,64}$");
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
    /** 없는 이메일로 로그인해도 응답 시간이 비슷하도록 비교용 더미 해시 */
    private static final String DUMMY_HASH = ENCODER.encode("dummy-password-0000");

    private final UserRepository userRepository;

    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public UserModel signup(String rawEmail, String companyName, String password, String passwordConfirm) {
        String email = normalizeEmail(rawEmail);
        if (email == null || !EMAIL.matcher(email).matches()) {
            throw new CoreException(ErrorType.INVALID_EMAIL_FORMAT);
        }
        if (password == null || !PASSWORD.matcher(password).matches()) {
            throw new CoreException(ErrorType.INVALID_PASSWORD);
        }
        if (!password.equals(passwordConfirm)) {
            throw new CoreException(ErrorType.PASSWORD_CONFIRM_MISMATCH);
        }
        if (userRepository.existsByEmail(email)) {
            throw new CoreException(ErrorType.EMAIL_ALREADY_REGISTERED);
        }
        try {
            return userRepository.save(new UserModel(email, companyName, ENCODER.encode(password)));
        } catch (DataIntegrityViolationException e) {
            throw new CoreException(ErrorType.EMAIL_ALREADY_REGISTERED);
        }
    }

    /** 존재하지 않는 이메일과 비밀번호 불일치를 같은 오류로 응답 */
    @Transactional(readOnly = true)
    public UserModel authenticate(String rawEmail, String password) {
        String email = normalizeEmail(rawEmail);
        if (email == null || !EMAIL.matcher(email).matches()) {
            throw new CoreException(ErrorType.INVALID_EMAIL_FORMAT);
        }
        UserModel user = userRepository.findByEmail(email).orElse(null);
        boolean matches = ENCODER.matches(password, user != null ? user.getPw() : DUMMY_HASH);
        if (user == null || !matches) {
            throw new CoreException(ErrorType.INVALID_CREDENTIALS);
        }
        return user;
    }

    @Transactional(readOnly = true)
    public UserModel get(Long userId) {
        return userRepository.find(userId).orElseThrow(() -> new CoreException(ErrorType.AUTH_REQUIRED));
    }
}
