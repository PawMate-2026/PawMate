package com.pawmate.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** @Scheduled 작업(산책 24시간 자동 확정 등)을 켠다. */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
