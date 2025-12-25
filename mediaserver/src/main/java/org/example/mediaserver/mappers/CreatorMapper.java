package org.example.mediaserver.mappers;

import org.springframework.stereotype.Component;
import org.example.grpc.Creator;
import org.example.mediaserver.entities.CreatorEntity;

@Component
public class CreatorMapper {

    public Creator toProto(CreatorEntity entity) {
        if (entity == null) {
            return null;
        }

        return Creator.newBuilder()
                .setId(String.valueOf(entity.getId()))
                .setName(entity.getName())
                .setEmail(entity.getEmail())
                .build();
    }

    public CreatorEntity toEntity(Creator proto) {
        if (proto == null) {
            return null;
        }

        CreatorEntity entity = new CreatorEntity();

        if (proto.getId() != null && !proto.getId().isEmpty()) {
            entity.setId(Long.parseLong(proto.getId()));
        }

        entity.setName(proto.getName());
        entity.setEmail(proto.getEmail());

        return entity;
    }
}