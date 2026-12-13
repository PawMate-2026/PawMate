package com.pawmate.pet.config;

import jakarta.servlet.MultipartConfigElement;
import org.springframework.boot.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;

/**
 * 파일 업로드 크기 제한 (서버 전체 적용).
 *
 * Spring Boot 기본값은 파일 1개 1MB라서, API.md의 "반려견 사진 2MB 이하"를 받으려면 늘려야 한다.
 * 여기서는 넉넉하게 10MB까지 받아 두고, 실제 2MB 제한은 PetService가 검사해서 400과 안내 메시지를 준다.
 * (서버 제한에 바로 걸리면 413과 일반 메시지만 나가기 때문)
 *
 * 공용 application.yaml을 고치지 않으려고 반려견 패키지에 두었다. 팀이 원하면
 * spring.servlet.multipart.max-file-size / max-request-size 설정으로 옮기고 이 클래스를 지우면 된다.
 */
@Configuration
public class PetImageUploadConfig {

    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        factory.setMaxFileSize(DataSize.ofMegabytes(10));
        factory.setMaxRequestSize(DataSize.ofMegabytes(11));
        return factory.createMultipartConfig();
    }
}
