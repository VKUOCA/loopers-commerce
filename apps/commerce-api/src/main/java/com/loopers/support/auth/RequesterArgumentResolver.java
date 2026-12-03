package com.loopers.support.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * 컨트롤러 파라미터에 Requester 를 넣어 준다.
 * - 로그인: HttpSession(쿠키 auth_session) 의 USER_ID
 * - 게스트: guest_session 쿠키 검증 후 해시
 */
@Component
@RequiredArgsConstructor
public class RequesterArgumentResolver implements HandlerMethodArgumentResolver {

    public static final String SESSION_USER_ID = "USER_ID";

    private final GuestTokenService guestTokenService;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return Requester.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
        if (request == null) {
            return new Requester(null, null, null);
        }
        Long userId = null;
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SESSION_USER_ID) instanceof Long id) {
            userId = id;
        }
        String guestHash = guestTokenService.fromRequest(request)
            .map(GuestTokenService.GuestToken::hash)
            .orElse(null);
        return new Requester(userId, guestHash, request.getRemoteAddr());
    }
}
