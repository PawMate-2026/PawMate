package com.pawmate.pet.dto;

/** PUT /api/members/me/pets/{petId}/image 응답 { "imageUrl": "/api/pets/3/image" } */
public record PetImageUrlResponse(String imageUrl) {
}
