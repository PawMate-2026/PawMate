package com.pawmate.common.exception;

import java.util.Map;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 서비스에서 "요청을 거절해야 할 때" 던지는 예외.
 * GlobalExceptionHandler가 { "status": 400, "message": "..." } 형태로 응답한다.
 *
 * 사용 예)
 *   throw ApiException.badRequest("잔액이 부족합니다.");
 *   throw ApiException.notFound("없는 산책입니다.");
 *   throw ApiException.forbidden("PROFILE_INCOMPLETE", "프로필을 먼저 완성해 주세요.",
 *           Map.of("ownerReady", true, "helperReady", false));
 */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    /** API.md에 코드 이름이 정해진 에러만 사용 (예: PROFILE_INCOMPLETE). 없으면 null */
    private final String code;
    /** 응답에 추가로 담을 값 (예: ownerReady, helperReady). 없으면 null */
    private final Map<String, Object> details;

    public ApiException(HttpStatus status, String message) {
        this(status, null, message, null);
    }

    public ApiException(HttpStatus status, String code, String message, Map<String, Object> details) {
        super(message);
        this.status = status;
        this.code = code;
        this.details = details;
    }

    public static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }

    public static ApiException unauthorized(String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, message);
    }

    public static ApiException forbidden(String message) {
        return new ApiException(HttpStatus.FORBIDDEN, message);
    }

    public static ApiException forbidden(String code, String message, Map<String, Object> details) {
        return new ApiException(HttpStatus.FORBIDDEN, code, message, details);
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message);
    }
}
