package com.pawmate.report.dto;

import com.pawmate.report.entity.ReportStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** PATCH /api/admin/reports/{reportId} 요청 */
public record ReportHandleRequest(
        @NotNull(message = "처리 상태를 선택해 주세요.")
        ReportStatus status,

        @Size(max = 500, message = "처리 메모는 500자 이하로 입력해 주세요.")
        String adminMemo,

        Boolean hidePost
) {
    // 컴팩트 생성자: 값이 들어온 직후 한 번 다듬는다.
    //  > hidePost를 안 보내면 false(숨기지 않음)로 본다.
    //  > 메모가 공백뿐이면 "메모 없음(null)"으로 본다.
    public ReportHandleRequest {
        hidePost = (hidePost != null) ? hidePost : false;
        adminMemo = (adminMemo == null || adminMemo.isBlank()) ? null : adminMemo.strip();
    }
}
