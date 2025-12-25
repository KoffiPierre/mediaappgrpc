package org.example.mediaclient.mapper;

import org.example.grpc.Video;
import org.example.grpc.UploadVideoRequest;
import org.example.mediaclient.dto.VideoDto;
import org.example.mediaclient.dto.UploadVideoRequestDto;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class VideoMapper {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CreatorMapper creatorMapper;

    /**
     * Convertit Video Proto → VideoDto
     */
    public VideoDto fromProtoToDto(Video proto) {
        if (proto == null) {
            return null;
        }

        VideoDto dto = new VideoDto();
        dto.setId(proto.getId());
        dto.setTitle(proto.getTitle());
        dto.setDescription(proto.getDescription());
        dto.setUrl(proto.getUrl());
        dto.setDurationSeconds(proto.getDurationSeconds());

        // Mapper le créateur
        if (proto.hasCreator()) {
            dto.setCreator(creatorMapper.fromProtoToDto(proto.getCreator()));
        }

        return dto;
    }

    /**
     * Convertit UploadVideoRequestDto → UploadVideoRequest Proto
     */
    public UploadVideoRequest fromDtoToUploadRequest(UploadVideoRequestDto dto) {
        if (dto == null) {
            return null;
        }

        UploadVideoRequest.Builder builder = UploadVideoRequest.newBuilder();

        if (dto.getTitle() != null) {
            builder.setTitle(dto.getTitle());
        }

        if (dto.getDescription() != null) {
            builder.setDescription(dto.getDescription());
        }

        if (dto.getUrl() != null) {
            builder.setUrl(dto.getUrl());
        }

        if (dto.getDurationSeconds() != null) {
            builder.setDurationSeconds(dto.getDurationSeconds());
        }

        if (dto.getCreator() != null) {
            builder.setCreator(creatorMapper.fromDtoToProto(dto.getCreator()));
        }

        return builder.build();
    }
}