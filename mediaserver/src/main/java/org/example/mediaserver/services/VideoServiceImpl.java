package org.example.mediaserver.services;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;

import org.example.grpc.Video;
import org.example.grpc.VideoIdRequest;
import org.example.grpc.UploadVideoRequest;
import org.example.grpc.VideoServiceGrpc;

import org.example.mediaserver.entities.CreatorEntity;
import org.example.mediaserver.entities.VideoEntity;
import org.example.mediaserver.mappers.VideoMapper;
import org.example.mediaserver.repositories.CreatorRepository;
import org.example.mediaserver.repositories.VideoRepository;

import java.util.Optional;

@GrpcService
public class VideoServiceImpl extends VideoServiceGrpc.VideoServiceImplBase {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private CreatorRepository creatorRepository;

    @Autowired
    private VideoMapper videoMapper;

    @Override
    public void uploadVideo(UploadVideoRequest request, StreamObserver<Video> responseObserver) {
        try {
            // Validation
            if (request.getTitle() == null || request.getTitle().isEmpty()) {
                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription("Le titre de la vidéo est obligatoire")
                                .asRuntimeException()
                );
                return;
            }

            if (request.getUrl() == null || request.getUrl().isEmpty()) {
                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription("L'URL de la vidéo est obligatoire")
                                .asRuntimeException()
                );
                return;
            }

            if (request.getCreator() == null || request.getCreator().getEmail().isEmpty()) {
                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription("Les informations du créateur sont obligatoires")
                                .asRuntimeException()
                );
                return;
            }

            // Récupérer ou créer le créateur
            CreatorEntity creator = getOrCreateCreator(request.getCreator());

            // Créer l'entité vidéo
            VideoEntity videoEntity = videoMapper.toEntity(request, creator);

            // Sauvegarder
            VideoEntity savedVideo = videoRepository.save(videoEntity);

            // Convertir en Proto
            Video videoResponse = videoMapper.toProto(savedVideo);

            // Envoyer la réponse
            responseObserver.onNext(videoResponse);
            responseObserver.onCompleted();

            System.out.println("✅ Vidéo uploadée : " + savedVideo.getTitle() + " (ID: " + savedVideo.getId() + ")");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'upload : " + e.getMessage());
            e.printStackTrace();
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Erreur interne : " + e.getMessage())
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void getVideo(VideoIdRequest request, StreamObserver<Video> responseObserver) {
        try {
            if (request.getId() == null || request.getId().isEmpty()) {
                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription("L'ID de la vidéo est obligatoire")
                                .asRuntimeException()
                );
                return;
            }

            Long videoId;
            try {
                videoId = Long.parseLong(request.getId());
            } catch (NumberFormatException e) {
                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription("L'ID doit être un nombre valide")
                                .asRuntimeException()
                );
                return;
            }

            Optional<VideoEntity> videoOptional = videoRepository.findById(videoId);

            if (!videoOptional.isPresent()) {
                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Aucune vidéo trouvée avec l'ID : " + videoId)
                                .asRuntimeException()
                );
                return;
            }

            Video videoResponse = videoMapper.toProto(videoOptional.get());
            responseObserver.onNext(videoResponse);
            responseObserver.onCompleted();

            System.out.println("✅ Vidéo récupérée : " + videoOptional.get().getTitle());

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la récupération : " + e.getMessage());
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Erreur interne")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }

    private CreatorEntity getOrCreateCreator(org.example.grpc.Creator creatorProto) {  // ← NOUVEAU PACKAGE
        Optional<CreatorEntity> existingCreator = creatorRepository.findByEmail(creatorProto.getEmail());

        if (existingCreator.isPresent()) {
            return existingCreator.get();
        }

        CreatorEntity newCreator = new CreatorEntity();
        newCreator.setName(creatorProto.getName());
        newCreator.setEmail(creatorProto.getEmail());

        return creatorRepository.save(newCreator);
    }
}