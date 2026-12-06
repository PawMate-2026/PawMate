package com.pawmate.pet.repository;

import com.pawmate.pet.entity.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 반려견 저장소.
 * 주의: Pet 엔티티를 통째로 조회하면 image_data(최대 2MB)까지 읽는다.
 * 목록·상세 조회는 사진 컬럼을 빼고 DTO로 조회하는 메서드를 따로 만들어 쓴다. (다음 작업)
 */
public interface PetRepository extends JpaRepository<Pet, Long> {
}
