package org.example.mediaserver.services;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.example.grpc.Creator;
import org.example.grpc.CreatorIdRequest;
import org.example.grpc.CreatorServiceGrpc;
import org.example.grpc.Video;
import org.example.grpc.VideoStream;
import org.example.mediaserver.entities.CreatorEntity;
import org.example.mediaserver.entities.VideoEntity;
import org.example.mediaserver.mappers.CreatorMapper;
import org.example.mediaserver.mappers.VideoMapper;
import org.example.mediaserver.repositories.CreatorRepository;
import org.example.mediaserver.repositories.VideoRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@GrpcService
public class CreatorServiceImpl extends CreatorServiceGrpc.CreatorServiceImplBase {

    @Autowired
    private CreatorRepository creatorRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private CreatorMapper creatorMapper;

    @Autowired
    private VideoMapper videoMapper;

    @Override
    public void getCreator(CreatorIdRequest request, StreamObserver<Creator> responseObserver) {
        try {
            Long creatorId = Long.parseLong(request.getId());
            Optional<CreatorEntity> creatorOptional = creatorRepository.findById(creatorId);

            if (!creatorOptional.isPresent()) {
                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Créateur non trouvé avec l'ID : " + creatorId)
                                .asRuntimeException()
                );
                return;
            }

            Creator creator = creatorMapper.toProto(creatorOptional.get());
            responseObserver.onNext(creator);
            responseObserver.onCompleted();

            System.out.println("✅ Créateur récupéré : " + creatorOptional.get().getName());

        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            responseObserver.onError(Status.INTERNAL.withCause(e).asRuntimeException());
        }
    }

    @Override
    public void getCreatorVideos(CreatorIdRequest request, StreamObserver<VideoStream> responseObserver) {
        try {
            Long creatorId = Long.parseLong(request.getId());

            if (!creatorRepository.existsById(creatorId)) {
                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Créateur non trouvé")
                                .asRuntimeException()
                );
                return;
            }

            List<VideoEntity> videoEntities = videoRepository.findByCreatorId(creatorId);

            List<Video> videos = videoEntities.stream()
                    .map(videoMapper::toProto)
                    .collect(Collectors.toList());

            VideoStream videoStream = VideoStream.newBuilder()
                    .addAllVideos(videos)
                    .build();

            responseObserver.onNext(videoStream);
            responseObserver.onCompleted();

            System.out.println("✅ " + videos.size() + " vidéo(s) récupérée(s) pour le créateur " + creatorId);

        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            responseObserver.onError(Status.INTERNAL.withCause(e).asRuntimeException());
        }
    }
}