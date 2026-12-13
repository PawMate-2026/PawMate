package com.pawmate.pet.dto;

import java.math.BigDecimal;

/**
 * 반려견 한 마리 (목록, 글 상세의 pet).
 * 사진은 데이터가 아니라 주소(imageUrl)만 준다. 사진이 없으면 null.
 */
public record PetResponse(
        Long petId,
        String name,
        Integer age,
        String breed,
        BigDecimal weight,
        String walkTendency,
        String caution,
        String imageUrl
) {
    /**
     * Repository의 JPQL(select new ...)이 부르는 생성자.
     * 사진 데이터(image_data, 최대 2MB)는 읽지 않고 "사진이 있는지"만 받는다.
     */
    public PetResponse(Long petId, String name, int age, String breed, BigDecimal weight,
                       String walkTendency, String caution, Boolean hasImage) {
        this(petId, name, age, breed, weight, walkTendency, caution,
                Boolean.TRUE.equals(hasImage) ? imageUrlOf(petId) : null);
    }

    public static String imageUrlOf(Long petId) {
        return "/api/pets/" + petId + "/image";
    }
}
