package com.example.demo_restaurant.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class MenuImageService {
    public static final String IMAGE_PATH = "/api/menu-images/";
    private static final long MAX_BYTES = 5 * 1024 * 1024;
    private static final Pattern FILE_NAME = Pattern.compile("[0-9a-f-]{36}\\.(?:jpg|png|webp)");
    private final Path directory;

    public MenuImageService(@Value("${app.menu-images.directory:uploads/menu-images}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    public String store(MultipartFile image) throws IOException {
        if (image.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wähle eine Bilddatei aus.");
        }
        if (image.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Das Bild darf höchstens 5 MB groß sein.");
        }
        byte[] content = image.getBytes();
        String extension = detectExtension(content);
        String filename = UUID.randomUUID() + "." + extension;
        Files.createDirectories(directory);
        Files.write(directory.resolve(filename), content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        return IMAGE_PATH + filename;
    }

    public Resource load(String filename) {
        if (!FILE_NAME.matcher(filename).matches()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Path file = directory.resolve(filename);
        if (!Files.isRegularFile(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return new FileSystemResource(file);
    }

    private String detectExtension(byte[] content) {
        if (startsWith(content, 0, 0xff, 0xd8, 0xff)) return "jpg";
        if (startsWith(content, 0, 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a)) return "png";
        if (startsWith(content, 0, 'R', 'I', 'F', 'F') && startsWith(content, 8, 'W', 'E', 'B', 'P')) return "webp";
        throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Wähle ein JPEG-, PNG- oder WebP-Bild.");
    }

    private boolean startsWith(byte[] content, int offset, int... signature) {
        if (content.length < offset + signature.length) return false;
        for (int i = 0; i < signature.length; i++) {
            if (Byte.toUnsignedInt(content[offset + i]) != signature[i]) return false;
        }
        return true;
    }
}