package org.example.mediaclient.controller;

import org.example.mediaclient.dto.CreatorDto;
import org.example.mediaclient.dto.VideoDto;
import org.example.mediaclient.service.CreatorServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/creators")
public class CreatorController {

    @Autowired
    private CreatorServiceClient creatorServiceClient;

    @GetMapping("/{id}")
    public ResponseEntity<CreatorDto> getCreator(@PathVariable String id) {
        try {
            CreatorDto creatorDto = creatorServiceClient.getCreator(id);
            return ResponseEntity.ok(creatorDto);
        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/{id}/videos")
    public ResponseEntity<List<VideoDto>> getCreatorVideos(@PathVariable String id) {
        try {
            List<VideoDto> videos = creatorServiceClient.getCreatorVideos(id);
            return ResponseEntity.ok(videos);
        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}