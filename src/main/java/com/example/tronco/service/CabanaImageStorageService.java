package com.example.tronco.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CabanaImageStorageService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CabanaImageStorageService.class);
    private static final long MAX_IMAGE_SIZE_BYTES = 10L * 1024 * 1024;
    private static final long MAX_IMAGE_PIXELS = 40_000_000L;

    private final Path uploadDirectory;

    public CabanaImageStorageService(@Value("${app.upload-dir:uploads/images}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public String store(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Uma imagem JPG ou PNG é obrigatória.");
        }
        if (image.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new IllegalArgumentException("A imagem não pode exceder 10 MB.");
        }

        String extension = detectExtension(image);
        String fileName = UUID.randomUUID() + extension;
        Path destination = uploadDirectory.resolve(fileName).normalize();
        if (!destination.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Caminho de imagem inválido.");
        }

        boolean destinationCreated = false;
        try {
            Files.createDirectories(uploadDirectory);
            try (InputStream input = image.getInputStream();
                    OutputStream output = Files.newOutputStream(
                            destination, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                destinationCreated = true;
                input.transferTo(output);
            }
        } catch (IOException e) {
            if (destinationCreated) {
                try {
                    Files.deleteIfExists(destination);
                } catch (IOException cleanupException) {
                    e.addSuppressed(cleanupException);
                }
            }
            throw new ImageStorageException("Não foi possível armazenar a imagem.", e);
        }

        return "images/" + fileName;
    }

    public void deleteManagedImage(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith("images/")) {
            return;
        }

        String fileName = imageUrl.substring("images/".length());
        int extensionIndex = fileName.lastIndexOf('.');
        if (extensionIndex < 0 || !fileName.substring(extensionIndex).matches("\\.(jpg|png)")) {
            return;
        }
        try {
            UUID id = UUID.fromString(fileName.substring(0, extensionIndex));
            if (!id.toString().equalsIgnoreCase(fileName.substring(0, extensionIndex))) {
                return;
            }
        } catch (IllegalArgumentException e) {
            return;
        }

        Path imagePath = uploadDirectory.resolve(fileName).normalize();
        if (!imagePath.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException("Caminho de imagem inválido.");
        }

        try {
            Files.deleteIfExists(imagePath);
        } catch (IOException e) {
            LOGGER.warn("Não foi possível remover a imagem armazenada {}", fileName, e);
        }
    }

    private String detectExtension(MultipartFile image) {
        try (InputStream input = image.getInputStream();
                ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {
            if (imageInput == null) {
                throw new IllegalArgumentException("O arquivo enviado não é uma imagem válida.");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("A imagem deve estar no formato JPG ou PNG.");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
                if (pixels <= 0 || pixels > MAX_IMAGE_PIXELS) {
                    throw new IllegalArgumentException("A imagem excede as dimensões permitidas.");
                }

                return switch (reader.getFormatName().toLowerCase(Locale.ROOT)) {
                    case "jpeg", "jpg" -> ".jpg";
                    case "png" -> ".png";
                    default -> throw new IllegalArgumentException("A imagem deve estar no formato JPG ou PNG.");
                };
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("O arquivo enviado não é uma imagem válida.", e);
        }
    }
}
