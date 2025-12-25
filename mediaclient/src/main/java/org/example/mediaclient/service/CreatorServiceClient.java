package org.example.mediaclient.service;

import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.grpc.Creator;
import org.example.grpc.CreatorIdRequest;
import org.example.grpc.CreatorServiceGrpc;
import org.example.grpc.VideoStream;
import org.example.mediaclient.dto.CreatorDto;
import org.example.mediaclient.dto.VideoDto;
import org.example.mediaclient.mapper.CreatorMapper;
import org.example.mediaclient.mapper.VideoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CreatorServiceClient {

    @GrpcClient("mediaserver")
    private CreatorServiceGrpc.CreatorServiceBlockingStub stub;

    @Autowired
    private CreatorMapper creatorMapper;

    @Autowired
    private VideoMapper videoMapper;

    public CreatorDto getCreator(String creatorId) {
        try {
            CreatorIdRequest request = CreatorIdRequest.newBuilder()
                    .setId(creatorId)
                    .build();

            Creator protoResponse = stub.getCreator(request);

            CreatorDto dtoResponse = creatorMapper.fromProtoToDto(protoResponse);

            System.out.println("✅ Créateur récupéré : " + dtoResponse.getName());

            return dtoResponse;

        } catch (StatusRuntimeException e) {
            System.err.println("❌ Erreur gRPC : " + e.getStatus());
            throw new RuntimeException("Créateur non trouvé : " + e.getMessage(), e);
        }
    }

    public List<VideoDto> getCreatorVideos(String creatorId) {
        try {
            CreatorIdRequest request = CreatorIdRequest.newBuilder()
                    .setId(creatorId)
                    .build();

            VideoStream protoResponse = stub.getCreatorVideos(request);

            List<VideoDto> videos = protoResponse.getVideosList().stream()
                    .map(videoMapper::fromProtoToDto)
                    .collect(Collectors.toList());

            System.out.println("✅ " + videos.size() + " vidéo(s) récupérée(s) pour le créateur " + creatorId);

            return videos;

        } catch (StatusRuntimeException e) {
            System.err.println("❌ Erreur gRPC : " + e.getStatus());
            throw new RuntimeException("Erreur lors de la récupération des vidéos : " + e.getMessage(), e);
        }
    }
}