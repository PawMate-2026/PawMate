package com.pawmate.pet.dto;

import java.time.LocalDateTime;

/** 주인 확인용 조회 결과 (사진 컬럼을 읽지 않으려고 엔티티 대신 사용) */
public record PetOwnership(Long petId, Long memberId, LocalDateTime deletedAt) {

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
