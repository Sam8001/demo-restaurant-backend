package com.example.demo_restaurant.controller;

import com.example.demo_restaurant.service.MenuImageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
public class MenuImageController {
    private final MenuImageService service;

    public MenuImageController(MenuImageService service) {
        this.service = service;
    }

    @PostMapping(value = "/api/admin/menu-images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImageResponse upload(@RequestParam("image") MultipartFile image) throws IOException {
        return new ImageResponse(service.store(image));
    }

    @GetMapping(MenuImageService.IMAGE_PATH + "{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable("filename") String filename) {
        Resource image = service.load(filename);
        MediaType type = filename.endsWith(".png") ? MediaType.IMAGE_PNG
                : filename.endsWith(".webp") ? MediaType.parseMediaType("image/webp") : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).header("X-Content-Type-Options", "nosniff").body(image);
    }

    public record ImageResponse(String imageUrl) {}
}