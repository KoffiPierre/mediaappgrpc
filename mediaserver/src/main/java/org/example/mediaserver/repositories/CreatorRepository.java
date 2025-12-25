package org.example.mediaserver.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.example.mediaserver.entities.CreatorEntity;

import java.util.Optional;

@Repository
public interface CreatorRepository extends JpaRepository<CreatorEntity, Long> {
    Optional<CreatorEntity> findByEmail(String email);
    boolean existsByEmail(String email);
}