package id.komdigi.nunggalai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import id.komdigi.nunggalai.exception.ResourceNotFoundException;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    public String storeFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Cannot upload empty file.");
        }
        if (file.getSize() > 2 * 1024 * 1024) { // 2MB
            throw new IllegalArgumentException("File size must not exceed 2MB.");
        }
        if (!Objects.equals(file.getContentType(), "application/pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed.");
        }

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath); // Create directory if it doesn't exist

            String fileName = UUID.randomUUID().toString() + "_" + StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
            Path targetLocation = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation);
            return "/uploads/" + fileName; // Return a relative URL or path
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file. Please try again!", ex);
        }
    }

    public Path loadFileAsPath(String filePath) {
        try {
            // filePath is like "/uploads/uuid_filename.pdf"
            // We need to extract just the filename from this path
            String fileName = Paths.get(filePath).getFileName().toString();
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path targetLocation = uploadPath.resolve(fileName).normalize();

            if (!Files.exists(targetLocation)) {
                throw new ResourceNotFoundException("File not found " + fileName);
            }
            return targetLocation;
        } catch (Exception ex) {
            throw new RuntimeException("Could not load file: " + filePath, ex);
        }
    }
}
