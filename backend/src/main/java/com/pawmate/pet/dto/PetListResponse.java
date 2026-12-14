package com.pawmate.pet.dto;

import java.util.List;

/** GET /api/members/me/pets 응답 { "pets": [...] } */
public record PetListResponse(List<PetResponse> pets) {
}
