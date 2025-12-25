package org.example.mediaclient.controller;

import org.example.mediaclient.dto.UploadVideoRequestDto;
import org.example.mediaclient.dto.VideoDto;
import org.example.mediaclient.dto.CreatorDto;
import org.example.mediaclient.service.VideoServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    @Autowired
    private VideoServiceClient videoServiceClient;

    /**
     * Upload une vidéo (version simple avec données en dur)
     * POST http://localhost:8080/api/videos/addVideo
     */
    @PostMapping("/addVideo")
    public ResponseEntity<VideoDto> uploadVideoSimple() {
        try {
            // Créer un créateur
            CreatorDto creator = new CreatorDto();
            creator.setName("Xproce");
            creator.setEmail("hirchoua.badr@gmail.com");

            // Créer la requête
            UploadVideoRequestDto request = new UploadVideoRequestDto();
            request.setTitle("grpc 101");
            request.setDescription("The gRPC 101 is an introductory course to master Grpc");
            request.setUrl("https://github.com/badrhr/gRPC101");
            request.setDurationSeconds(380);
            request.setCreator(creator);

            // Appeler le service gRPC
            VideoDto videoDto = videoServiceClient.uploadVideo(request);

            System.out.println("📹 Vidéo uploadée : " + videoDto);

            return ResponseEntity.status(HttpStatus.CREATED).body(videoDto);

        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Upload une vidéo (version complète avec JSON en entrée)
     * POST http://localhost:8080/api/videos
     * Body (JSON) : { "title": "...", "description": "...", etc. }
     */
    @PostMapping
    public ResponseEntity<VideoDto> uploadVideo(@RequestBody UploadVideoRequestDto request) {
        try {
            VideoDto videoDto = videoServiceClient.uploadVideo(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(videoDto);
        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Récupère une vidéo par son ID
     * GET http://localhost:8080/api/videos/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<VideoDto> getVideo(@PathVariable String id) {
        try {
            VideoDto videoDto = videoServiceClient.getVideo(id);
            return ResponseEntity.ok(videoDto);
        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}