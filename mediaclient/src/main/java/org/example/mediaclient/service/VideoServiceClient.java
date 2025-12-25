package org.example.mediaclient.service;

import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.grpc.Video;
import org.example.grpc.VideoIdRequest;
import org.example.grpc.VideoServiceGrpc;
import org.example.grpc.UploadVideoRequest;
import org.example.mediaclient.dto.VideoDto;
import org.example.mediaclient.dto.UploadVideoRequestDto;
import org.example.mediaclient.mapper.VideoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VideoServiceClient {

    @GrpcClient("mediaserver")
    private VideoServiceGrpc.VideoServiceBlockingStub stub;

    @Autowired
    private VideoMapper videoMapper;

    public VideoDto uploadVideo(UploadVideoRequestDto requestDto) {
        try {
            UploadVideoRequest protoRequest = videoMapper.fromDtoToUploadRequest(requestDto);

            Video protoResponse = stub.uploadVideo(protoRequest);

            VideoDto dtoResponse = videoMapper.fromProtoToDto(protoResponse);

            System.out.println("✅ Vidéo uploadée avec succès : " + dtoResponse.getTitle());

            return dtoResponse;

        } catch (StatusRuntimeException e) {
            System.err.println("❌ Erreur gRPC : " + e.getStatus());
            throw new RuntimeException("Erreur lors de l'upload de la vidéo : " + e.getMessage(), e);
        }
    }

    public VideoDto getVideo(String videoId) {
        try {
            VideoIdRequest request = VideoIdRequest.newBuilder()
                    .setId(videoId)
                    .build();

            Video protoResponse = stub.getVideo(request);

            VideoDto dtoResponse = videoMapper.fromProtoToDto(protoResponse);

            System.out.println("✅ Vidéo récupérée : " + dtoResponse.getTitle());

            return dtoResponse;

        } catch (StatusRuntimeException e) {
            System.err.println("❌ Erreur gRPC : " + e.getStatus());
            throw new RuntimeException("Vidéo non trouvée : " + e.getMessage(), e);
        }
    }
}