package com.pawmate.report.dto;

import com.pawmate.report.entity.ReportReasonType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * POST /api/posts/{postId}/reports 요청.
 * reasonType에 정해진 값
 * (AD-광고, IRRELEVANT-산책과 무관, INAPPROPRIATE-부적절, OTHER-직접 입력)이 아닌 글자가 오면
 * JSON을 읽는 단계에서 실패하고, GlobalExceptionHandler가 400으로 응답
 */


public record ReportCreateRequest(
        @NotNull(message = "신고 사유를 선택해 주세요.")
        ReportReasonType reasonType,

        @Size(max = 500, message = "신고 내용은 500자 이하로 입력해 주세요.")
        String reasonDetail
) {
    // 컴팩트 생성자 : 값이 들어온 직후 한 번 다듬는다.
    //  > 앞뒤 공백을 지우고, 공백만 있으면 "내용 없음(null)"으로 본다.
    //  > 그래서 서비스에서는 reasonDetail == null 하나만 확인하면 된다.
    public ReportCreateRequest {
        reasonDetail = (reasonDetail == null || reasonDetail.isBlank()) ? null : reasonDetail.strip();
    }
}
