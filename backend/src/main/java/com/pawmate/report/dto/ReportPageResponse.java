package com.pawmate.report.dto;

import com.pawmate.report.entity.Report;
import java.util.List;
import org.springframework.data.domain.Page;

/** GET /api/admin/reports 응답 (목록 + 페이지 정보, API.md 공통 목록 형식) */
public record ReportPageResponse(
        List<ReportListItemResponse> content,
        int page,
        int size,
        long totalElements
) {
    public static ReportPageResponse from(Page<Report> result) {
        return new ReportPageResponse(
                result.getContent().stream().map(ReportListItemResponse::from).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements());
    }
}
