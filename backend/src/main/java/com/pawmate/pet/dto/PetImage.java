package com.pawmate.pet.dto;

/** 반려견 사진 (GET /api/pets/{petId}/image 에서만 읽음) */
public record PetImage(byte[] data, String contentType) {
}
