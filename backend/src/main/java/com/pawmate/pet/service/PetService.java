package com.pawmate.pet.service;

import com.pawmate.common.exception.ApiException;
import com.pawmate.member.entity.Member;
import com.pawmate.member.service.MemberService;
import com.pawmate.pet.dto.PetIdResponse;
import com.pawmate.pet.dto.PetImage;
import com.pawmate.pet.dto.PetImageUrlResponse;
import com.pawmate.pet.dto.PetListResponse;
import com.pawmate.pet.dto.PetOwnership;
import com.pawmate.pet.dto.PetRequest;
import com.pawmate.pet.dto.PetResponse;
import com.pawmate.pet.entity.Pet;
import com.pawmate.pet.repository.PetRepository;
import java.io.IOException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 반려견 관리 (마이페이지 견주 프로필).
 *
 * 사진(image_data)은 최대 2MB라, 사진 조회 API(getImage) 말고는 절대 읽지 않는다.
 * 그래서 Pet 엔티티를 findById로 읽지 않고, PetRepository의 DTO 조회·update 쿼리를 쓴다.
 *
 * [다른 기능에서 부를 메서드]
 *   requireMyActivePet(memberId, petId): 내 반려견이고 삭제되지 않았는지 확인 (글 작성 등)
 */
@Service
@RequiredArgsConstructor
public class PetService {

    static final long MAX_IMAGE_BYTES = 2L * 1024 * 1024; // 2MB (API.md)

    private final PetRepository petRepository;
    private final MemberService memberService;

    /** 내 반려견 목록 (삭제된 반려견 제외) */
    @Transactional(readOnly = true)
    public PetListResponse getMyPets(Long memberId) {
        memberService.getActiveMember(memberId);
        return new PetListResponse(petRepository.findResponsesByMemberId(memberId));
    }

    /** 반려견 추가 */
    @Transactional
    public PetIdResponse add(Long memberId, PetRequest request) {
        Member member = memberService.getActiveMember(memberId);
        Pet pet = petRepository.save(Pet.builder()
                .member(member)
                .name(request.name().strip())
                .age(request.age())
                .breed(request.breed().strip())
                .weight(request.weight())
                .walkTendency(blankToNull(request.walkTendency()))
                .caution(blankToNull(request.caution()))
                .build());
        return new PetIdResponse(pet.getId());
    }

    /** 반려견 수정 (내 반려견만) */
    @Transactional
    public PetIdResponse update(Long memberId, Long petId, PetRequest request) {
        requireMyActivePet(memberId, petId);
        petRepository.updateInfo(petId, request.name().strip(), request.age(), request.breed().strip(),
                request.weight(), blankToNull(request.walkTendency()), blankToNull(request.caution()));
        return new PetIdResponse(petId);
    }

    /**
     * 반려견 삭제 (소프트 삭제, deleted_at 기록).
     * 모집 중인 글이나 진행 중인 산책에 쓰이는 반려견은 400.
     */
    @Transactional
    public void delete(Long memberId, Long petId) {
        requireMyActivePet(memberId, petId);
        if (petRepository.isUsedByOpenPost(petId)) {
            throw ApiException.badRequest("모집 중인 글에 등록된 반려견은 삭제할 수 없습니다. 글을 먼저 삭제해 주세요.");
        }
        if (petRepository.isInActiveWalk(petId)) {
            throw ApiException.badRequest("진행 중인 산책이 있는 반려견은 삭제할 수 없습니다.");
        }
        petRepository.softDelete(petId, LocalDateTime.now());
    }

    /** 반려견 사진 등록·변경 (jpg, jpeg, png / 2MB 이하). 이미 있으면 덮어쓴다. */
    @Transactional
    public PetImageUrlResponse uploadImage(Long memberId, Long petId, MultipartFile file) {
        requireMyActivePet(memberId, petId);
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("사진 파일(file)이 필요합니다.");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw ApiException.badRequest("사진은 2MB 이하만 올릴 수 있습니다.");
        }

        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException e) {
            throw ApiException.badRequest("사진 파일을 읽을 수 없습니다.");
        }
        // 확장자나 브라우저가 보낸 Content-Type은 바꿀 수 있으므로, 파일 앞부분(매직 넘버)으로 형식을 판단한다.
        String contentType = detectImageType(data);
        if (contentType == null) {
            throw ApiException.badRequest("사진은 jpg, jpeg, png 형식만 올릴 수 있습니다.");
        }

        petRepository.updateImage(petId, data, contentType);
        return new PetImageUrlResponse(PetResponse.imageUrlOf(petId));
    }

    /** 반려견 사진 조회 (로그인 불필요). 사진이 없거나 반려견이 없으면 404 */
    @Transactional(readOnly = true)
    public PetImage getImage(Long petId) {
        return petRepository.findImage(petId)
                .filter(image -> image.data() != null && image.contentType() != null)
                .orElseThrow(() -> ApiException.notFound("사진이 없습니다."));
    }

    /** 내 반려견이고 삭제되지 않았는지 확인. 없거나 삭제됨 404, 남의 반려견 403 */
    @Transactional(readOnly = true)
    public void requireMyActivePet(Long memberId, Long petId) {
        PetOwnership pet = petRepository.findOwnershipById(petId)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> ApiException.notFound("반려견을 찾을 수 없습니다."));
        if (!pet.memberId().equals(memberId)) {
            throw ApiException.forbidden("내 반려견이 아닙니다.");
        }
    }

    /** JPEG: FF D8 FF, PNG: 89 50 4E 47 0D 0A 1A 0A */
    private static String detectImageType(byte[] data) {
        if (data.length >= 3 && (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        byte[] png = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        if (data.length >= png.length) {
            for (int i = 0; i < png.length; i++) {
                if (data[i] != png[i]) {
                    return null;
                }
            }
            return "image/png";
        }
        return null;
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.strip();
    }
}
