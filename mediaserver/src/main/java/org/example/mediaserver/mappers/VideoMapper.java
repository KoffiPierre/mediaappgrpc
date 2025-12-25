package org.example.mediaserver.mappers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.example.grpc.Video;
import org.example.grpc.UploadVideoRequest;
import org.example.mediaserver.entities.VideoEntity;
import org.example.mediaserver.entities.CreatorEntity;

@Component
public class VideoMapper {

    @Autowired
    private CreatorMapper creatorMapper;

    public Video toProto(VideoEntity entity) {
        if (entity == null) {
            return null;
        }

        Video.Builder builder = Video.newBuilder()
                .setId(String.valueOf(entity.getId()))
                .setTitle(entity.getTitle())
                .setUrl(entity.getUrl())
                .setDurationSeconds(entity.getDurationSeconds());

        if (entity.getDescription() != null) {
            builder.setDescription(entity.getDescription());
        }

        if (entity.getCreator() != null) {
            builder.setCreator(creatorMapper.toProto(entity.getCreator()));
        }

        return builder.build();
    }

    public VideoEntity toEntity(UploadVideoRequest request, CreatorEntity creator) {
        if (request == null) {
            return null;
        }

        VideoEntity entity = new VideoEntity();
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setUrl(request.getUrl());
        entity.setDurationSeconds(request.getDurationSeconds());
        entity.setCreator(creator);

        return entity;
    }
}