package com.pawmate.member.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.member.dto.DeviceTokenRequest;
import com.pawmate.member.entity.DeviceToken;
import com.pawmate.member.entity.Member;
import com.pawmate.member.repository.DeviceTokenRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 푸시(FCM) 기기 토큰 등록·삭제.
 * 같은 토큰이 이미 있으면(다른 계정으로 쓰던 기기 등) 지금 회원 것으로 옮긴다.
 */
@Service
@RequiredArgsConstructor
public class DeviceTokenService {

    private final DeviceTokenRepository deviceTokenRepository;
    private final MemberService memberService;

    /** 등록 결과. created가 true면 새로 만듦(201), false면 기존 토큰을 옮김(200) */
    public record RegisterResult(Long deviceTokenId, boolean created) {
    }

    @Transactional
    public RegisterResult register(Long memberId, DeviceTokenRequest request) {
        Member member = memberService.getActiveMember(memberId);
        String token = request.token().strip();

        Optional<DeviceToken> existing = deviceTokenRepository.findByToken(token);
        if (existing.isPresent()) {
            DeviceToken deviceToken = existing.get();
            deviceToken.reassign(member, request.platform());
            return new RegisterResult(deviceToken.getId(), false);
        }

        try {
            DeviceToken saved = deviceTokenRepository.saveAndFlush(DeviceToken.builder()
                    .member(member)
                    .token(token)
                    .platform(request.platform())
                    .build());
            return new RegisterResult(saved.getId(), true);
        } catch (DataIntegrityViolationException e) {
            // 같은 토큰이 동시에 두 번 등록된 경우. 다시 누르면 "옮기기"로 처리된다.
            throw ApiException.conflict("이미 등록 중인 기기입니다. 다시 시도해 주세요.");
        }
    }

    /** 내 기기만 삭제 가능 */
    @Transactional
    public void delete(Long memberId, Long deviceTokenId) {
        DeviceToken deviceToken = deviceTokenRepository.findById(deviceTokenId)
                .orElseThrow(() -> ApiException.notFound("기기를 찾을 수 없습니다."));
        if (!deviceToken.getMember().getId().equals(memberId)) {
            throw ApiException.forbidden("내 기기만 삭제할 수 있습니다.");
        }
        deviceTokenRepository.delete(deviceToken);
    }
}
