package com.pawmate.report.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.member.entity.Member;
import com.pawmate.member.entity.MemberStatus;
import com.pawmate.member.repository.MemberRepository;
import com.pawmate.post.entity.Post;
import com.pawmate.post.entity.PostVisibility;
import com.pawmate.post.repository.PostRepository;
import com.pawmate.report.dto.ReportCreateRequest;
import com.pawmate.report.dto.ReportCreateResponse;
import com.pawmate.report.entity.Report;
import com.pawmate.report.entity.ReportReasonType;
import com.pawmate.report.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 게시글 신고 서비스.
 *
 * [회원이 쓰는 기능] create
 *   글 하나에 대해 신고를 한 건 저장한다. 처리(검토, 숨김)는 관리자 API에서 한다.
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    /** 게시글 신고 */
    @Transactional
    public ReportCreateResponse create(Long memberId, Long postId, ReportCreateRequest request) {
        // 1. 사유가 "직접 입력(OTHER)"이면 신고 내용이 꼭 있어야 한다.
        //  > 공백만 보낸 경우는 ReportCreateRequest에서 이미 null로 바꿔 두었다.
        if (request.reasonType() == ReportReasonType.OTHER && request.reasonDetail() == null) {
            throw ApiException.badRequest("직접 입력을 선택하면 신고 내용을 입력해야 합니다.");
        }

        // 2. 신고하는 회원 조회 (탈퇴한 회원은 신고할 수 없음)
        Member reporter = memberRepository.findById(memberId)
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .orElseThrow(() -> ApiException.notFound("회원을 찾을 수 없습니다."));

        // 3. 신고 대상 글 조회
        //  > 숨김(HIDDEN), 삭제(DELETED)된 글은 화면에 보이지 않으므로 "없는 글"과 똑같이 404로 처리한다.
        Post post = postRepository.findById(postId)
                .filter(p -> p.getVisibility() == PostVisibility.VISIBLE)
                .orElseThrow(() -> ApiException.notFound("없거나 삭제된 글입니다."));

        // 4. 내 글은 신고할 수 없다.
        if (post.getMember().getId().equals(memberId)) {
            throw ApiException.badRequest("내 글은 신고할 수 없습니다.");
        }

        // 5. 같은 글을 두 번 신고할 수 없다.
        if (reportRepository.existsByReporterIdAndPostId(memberId, postId)) {
            throw ApiException.conflict("이미 신고한 글입니다.");
        }

        // 6. 저장
        //  > 5번 확인과 저장 사이에 같은 요청이 동시에 두 번 들어오면(버튼 연타 등)
        //    DB의 유니크 키(uk_report_reporter_post)가 두 번째 저장을 막는다. 이때도 409로 응답한다.
        //  > saveAndFlush: 저장을 바로 DB에 반영해야 유니크 키 오류를 이 자리에서 잡을 수 있다.
        try {
            Report report = reportRepository.saveAndFlush(Report.builder()
                    .reporter(reporter)
                    .post(post)
                    .reasonType(request.reasonType())
                    .reasonDetail(request.reasonDetail())
                    .build());
            return ReportCreateResponse.from(report);
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("이미 신고한 글입니다.");
        }
    }
}
