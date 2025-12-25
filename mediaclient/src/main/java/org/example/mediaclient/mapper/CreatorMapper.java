package org.example.mediaclient.mapper;

import org.example.grpc.Creator;
import org.example.mediaclient.dto.CreatorDto;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CreatorMapper {

    @Autowired
    private ModelMapper modelMapper;

    public CreatorDto fromProtoToDto(Creator proto) {
        if (proto == null) {
            return null;
        }

        CreatorDto dto = new CreatorDto();
        dto.setId(proto.getId());
        dto.setName(proto.getName());
        dto.setEmail(proto.getEmail());

        return dto;
    }

    public Creator fromDtoToProto(CreatorDto dto) {
        if (dto == null) {
            return null;
        }

        Creator.Builder builder = Creator.newBuilder();

        if (dto.getId() != null && !dto.getId().isEmpty()) {
            builder.setId(dto.getId());
        }

        if (dto.getName() != null) {
            builder.setName(dto.getName());
        }

        if (dto.getEmail() != null) {
            builder.setEmail(dto.getEmail());
        }

        return builder.build();
    }
}