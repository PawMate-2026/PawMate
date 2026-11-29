package com.pawmate.common.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * 모든 에러를 API.md의 공통 에러 응답으로 통일한다.
 *   { "status": 400, "message": "제목은 필수입니다." }
 *
 * - 서비스 로직 거절: ApiException
 * - @Valid 검증 실패, JSON 형식 오류, 없는 주소, 지원 안 하는 메서드 등 Spring MVC 예외: 부모 클래스가 처리하고
 *   handleExceptionInternal에서 우리 형식으로 바꿈
 * - 그 외 예상 못 한 예외: 500 (자세한 내용은 서버 로그에만 남기고 응답에는 노출하지 않음)
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String INVALID_REQUEST = "요청 값이 올바르지 않습니다.";
    private static final String SERVER_ERROR = "서버 오류가 발생했습니다.";

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Object> handleApiException(ApiException e) {
        Map<String, Object> body = body(e.getStatus().value(), e.getMessage());
        if (e.getCode() != null) {
            body.put("code", e.getCode());
        }
        if (e.getDetails() != null) {
            body.putAll(e.getDetails());
        }
        return ResponseEntity.status(e.getStatus()).body(body);
    }

    /** 컨트롤러 파라미터에 붙인 @Min, @NotBlank 등 검증 실패 */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .findFirst()
                .orElse(INVALID_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(body(HttpStatus.BAD_REQUEST.value(), message));
    }

    /** 예상 못 한 예외는 500. 401/403은 Security 필터가 처리하도록 다시 던진다. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception e) throws Exception {
        if (e instanceof AccessDeniedException || e instanceof AuthenticationException) {
            throw e;
        }
        log.error("처리되지 않은 예외", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(body(HttpStatus.INTERNAL_SERVER_ERROR.value(), SERVER_ERROR));
    }

    /** Spring MVC가 던지는 표준 예외(400, 404, 405, 415 등)의 응답 본문을 우리 형식으로 바꾼다. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object ignoredBody, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        if (statusCode.is5xxServerError()) {
            log.error("서버 오류", ex);
        }
        return ResponseEntity.status(statusCode)
                .headers(headers)
                .body(body(statusCode.value(), messageOf(ex, statusCode)));
    }

    private String messageOf(Exception ex, HttpStatusCode statusCode) {
        if (ex instanceof MethodArgumentNotValidException e) {
            return e.getBindingResult().getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .filter(m -> m != null && !m.isBlank())
                    .findFirst()
                    .orElse(INVALID_REQUEST);
        }
        if (ex instanceof MissingServletRequestParameterException e) {
            return "'" + e.getParameterName() + "' 값이 필요합니다.";
        }
        int code = statusCode.value();
        if (code == 404) {
            return "요청한 주소를 찾을 수 없습니다.";
        }
        if (code == 405) {
            return "지원하지 않는 요청 방식입니다.";
        }
        if (code == 415) {
            return "지원하지 않는 요청 형식입니다.";
        }
        return statusCode.is5xxServerError() ? SERVER_ERROR : INVALID_REQUEST;
    }

    private static Map<String, Object> body(int status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("message", message);
        return body;
    }
}
