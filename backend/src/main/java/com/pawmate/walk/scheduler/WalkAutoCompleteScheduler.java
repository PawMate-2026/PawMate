package com.pawmate.walk.scheduler;

import com.pawmate.walk.repository.WalkRepository;
import com.pawmate.walk.service.WalkService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 도우미가 완료를 요청한 뒤 24시간 동안 견주가 확인하지 않으면 자동으로 확인된 것으로 처리한다.
 * 1분마다 대상을 찾고, 산책 한 건씩 따로 트랜잭션으로 처리한다. (한 건이 실패해도 나머지는 계속)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WalkAutoCompleteScheduler {

    private final WalkRepository walkRepository;
    private final WalkService walkService;

    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void autoCompleteExpiredWalks() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(WalkService.AUTO_COMPLETE_HOURS);
        List<Long> walkIds = walkRepository.findIdsToAutoComplete(threshold);
        for (Long walkId : walkIds) {
            try {
                if (walkService.autoComplete(walkId)) {
                    log.info("[산책] 자동 확정 완료: walkId={}", walkId);
                }
            } catch (RuntimeException e) {
                log.warn("[산책] 자동 확정 실패(다음 주기에 다시 시도): walkId={}, {}", walkId, e.getMessage());
            }
        }
    }
}
