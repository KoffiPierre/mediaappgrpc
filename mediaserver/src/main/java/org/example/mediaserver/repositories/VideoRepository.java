package org.example.mediaserver.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.example.mediaserver.entities.VideoEntity;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<VideoEntity, Long> {
    List<VideoEntity> findByCreatorId(Long creatorId);
    List<VideoEntity> findByTitleContainingIgnoreCase(String title);
}