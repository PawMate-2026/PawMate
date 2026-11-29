package com.pawmate.common.security;

/**
 * accessToken이 만료되었거나, 위조/손상되었거나, 그 토큰의 회원이 없거나 탈퇴했을 때 던지는 예외.
 * 메시지는 그대로 401 응답(또는 STOMP 에러)에 써도 되는 문장이다.
 */
public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }
}
