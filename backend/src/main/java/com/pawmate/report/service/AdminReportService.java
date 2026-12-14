package com.pawmate.report.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.member.entity.Member;
import com.pawmate.member.entity.MemberAuthority;
import com.pawmate.member.entity.MemberStatus;
import com.pawmate.member.repository.MemberRepository;
import com.pawmate.post.entity.Post;
import com.pawmate.post.entity.PostVisibility;
import com.pawmate.post.repository.PostRepository;
import com.pawmate.report.dto.PostVisibilityResponse;
import com.pawmate.report.dto.ReportDetailResponse;
import com.pawmate.report.dto.ReportHandleRequest;
import com.pawmate.report.dto.ReportHandleResponse;
import com.pawmate.report.dto.ReportPageResponse;
import com.pawmate.report.entity.Report;
import com.pawmate.report.entity.ReportStatus;
import com.pawmate.report.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 관리자용 신고·게시글 관리 서비스.
 *
 * [조회] getReports(목록), getReport(상세)
 * [변경] handle(신고 처리), changePostVisibility(글 숨김/해제)
 *
 * 컨트롤러의 @PreAuthorize가 1차로 ADMIN만 들여보내고,
 * 변경 기능은 여기서 한 번 더 "DB에 진짜 관리자로 등록된 회원인지" 확인한다.
 * (handledBy에 기록할 관리자 회원이 실제로 있어야 하기 때문)
 */
@Service
@RequiredArgsConstructor
public class AdminReportService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ReportRepository reportRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    /** 신고 목록 (최신순, status가 없으면 전체) */
    @Transactional(readOnly = true)
    public ReportPageResponse getReports(ReportStatus status, int page, int size) {
        // 1. 페이지 값 확인
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw ApiException.badRequest("page는 0 이상, size는 1 이상 " + MAX_PAGE_SIZE + " 이하여야 합니다.");
        }

        // 2. 최신순 정렬 (접수 시각이 같으면 번호가 큰 것 먼저)
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt", "id"));

        // 3. status가 있으면 그 상태만, 없으면 전체
        Page<Report> result = (status == null)
                ? reportRepository.findAllBy(pageable)
                : reportRepository.findByStatus(status, pageable);

        return ReportPageResponse.from(result);
    }

    /** 신고 상세 */
    @Transactional(readOnly = true)
    public ReportDetailResponse getReport(Long reportId) {
        Report report = reportRepository.findDetailById(reportId)
                .orElseThrow(() -> ApiException.notFound("없는 신고입니다."));
        return ReportDetailResponse.from(report);
    }

    /** 신고 처리 (상태 변경 + 필요하면 글 숨김) */
    @Transactional
    public ReportHandleResponse handle(Long adminId, Long reportId, ReportHandleRequest request) {
        // 1. 바꿀 수 있는 상태인지 확인 (다시 '접수됨(PENDING)'으로 되돌릴 수는 없음)
        if (request.status() == ReportStatus.PENDING) {
            throw ApiException.badRequest("처리 상태는 REVIEWING, RESOLVED, REJECTED 중 하나여야 합니다.");
        }

        // 2. 글 숨김은 '처리 완료(RESOLVED)'일 때만 같이 할 수 있다.
        if (request.hidePost() && request.status() != ReportStatus.RESOLVED) {
            throw ApiException.badRequest("게시글 숨김은 처리 완료(RESOLVED)일 때만 할 수 있습니다.");
        }

        // 3. 처리하는 관리자 확인
        Member admin = findAdmin(adminId);

        // 4. 신고 조회
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> ApiException.notFound("없는 신고입니다."));

        // 5. 이미 끝난 신고(RESOLVED, REJECTED)는 다시 바꿀 수 없다.
        if (report.isClosed()) {
            throw ApiException.badRequest("이미 처리된 신고입니다.");
        }

        // 6. 신고 상태 변경 (처리한 관리자, 처리 시각도 같이 기록)
        report.handle(request.status(), admin, request.adminMemo());

        // 7. hidePost=true면 글도 숨김
        //  > 작성자가 이미 삭제한(DELETED) 글은 그대로 둔다. (삭제가 숨김보다 강한 상태)
        //  > 같은 트랜잭션 안이라서, 둘 중 하나라도 실패하면 둘 다 취소된다.
        Post post = report.getPost();
        if (request.hidePost() && post.getVisibility() == PostVisibility.VISIBLE) {
            post.changeVisibility(PostVisibility.HIDDEN);
        }

        // 엔티티 값만 바꾸면 트랜잭션이 끝날 때 JPA가 알아서 UPDATE 한다. (save를 안 불러도 됨: 변경 감지)
        return ReportHandleResponse.from(report);
    }

    /** 게시글 숨김/해제 (신고와 별개로) */
    @Transactional
    public PostVisibilityResponse changePostVisibility(Long adminId, Long postId, PostVisibility visibility) {
        // 1. 관리자는 VISIBLE, HIDDEN만 설정할 수 있다. (DELETED는 작성자만)
        if (visibility == PostVisibility.DELETED) {
            throw ApiException.badRequest("노출 상태는 VISIBLE 또는 HIDDEN만 설정할 수 있습니다.");
        }

        // 2. 관리자 확인
        findAdmin(adminId);

        // 3. 글 조회
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> ApiException.notFound("없는 글입니다."));

        // 4. 작성자가 삭제한 글은 되살리거나 숨길 수 없다.
        if (post.getVisibility() == PostVisibility.DELETED) {
            throw ApiException.badRequest("삭제된 글은 바꿀 수 없습니다.");
        }

        // 5. 변경
        post.changeVisibility(visibility);
        return PostVisibilityResponse.from(post);
    }

    /** DB에 ADMIN으로 등록된 정상 회원인지 확인. 아니면 403 */
    private Member findAdmin(Long adminId) {
        return memberRepository.findById(adminId)
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .filter(m -> m.getAuthority() == MemberAuthority.ADMIN)
                .orElseThrow(() -> ApiException.forbidden("관리자만 사용할 수 있습니다."));
    }
}
