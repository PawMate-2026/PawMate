package com.pawmate.pet.controller;

import com.pawmate.common.exception.ApiException;
import com.pawmate.common.security.AuthMember;
import com.pawmate.pet.dto.PetIdResponse;
import com.pawmate.pet.dto.PetImage;
import com.pawmate.pet.dto.PetImageUrlResponse;
import com.pawmate.pet.dto.PetListResponse;
import com.pawmate.pet.dto.PetRequest;
import com.pawmate.pet.service.PetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** 반려견 API (마이페이지). 사진 조회만 로그인 없이 열려 있다. (SecurityConfig 공개 목록) */
@RestController
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    /** 내 반려견 목록 */
    @GetMapping("/api/members/me/pets")
    public PetListResponse getMyPets(@AuthenticationPrincipal AuthMember me) {
        return petService.getMyPets(requireLogin(me));
    }

    /** 반려견 추가 */
    @PostMapping("/api/members/me/pets")
    @ResponseStatus(HttpStatus.CREATED)
    public PetIdResponse add(@AuthenticationPrincipal AuthMember me, @Valid @RequestBody PetRequest request) {
        return petService.add(requireLogin(me), request);
    }

    /** 반려견 수정 */
    @PutMapping("/api/members/me/pets/{petId}")
    public PetIdResponse update(@AuthenticationPrincipal AuthMember me, @PathVariable Long petId,
                                @Valid @RequestBody PetRequest request) {
        return petService.update(requireLogin(me), petId, request);
    }

    /** 반려견 삭제 (소프트 삭제) */
    @DeleteMapping("/api/members/me/pets/{petId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthMember me, @PathVariable Long petId) {
        petService.delete(requireLogin(me), petId);
    }

    /** 반려견 사진 등록·변경 (multipart/form-data, 파일 필드 이름 file) */
    @PutMapping("/api/members/me/pets/{petId}/image")
    public PetImageUrlResponse uploadImage(@AuthenticationPrincipal AuthMember me, @PathVariable Long petId,
                                           @RequestParam(value = "file", required = false) MultipartFile file) {
        return petService.uploadImage(requireLogin(me), petId, file);
    }

    /** 반려견 사진 조회 (로그인 불필요, JSON이 아니라 이미지 파일 자체) */
    @GetMapping("/api/pets/{petId}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long petId) {
        PetImage image = petService.getImage(petId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .cacheControl(CacheControl.noCache()) // 사진을 바꾸면 바로 보이도록 매번 확인
                .body(image.data());
    }

    /** permit-all 모드에서 토큰/X-Test-Member-Id 헤더 없이 부르면 me가 null이다. */
    private Long requireLogin(AuthMember me) {
        if (me == null) {
            throw ApiException.unauthorized("인증이 필요합니다.");
        }
        return me.memberId();
    }
}
