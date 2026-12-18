package com.example.tronco.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class CabanaImageStorageServiceTest {

    @TempDir
    Path tempDirectory;

    private CabanaImageStorageService storageService;

    @BeforeEach
    void setUp() {
        storageService = new CabanaImageStorageService(tempDirectory.toString());
    }

    @Test
    void storeUsesGeneratedPathInsteadOfClientFilename() throws Exception {
        MockMultipartFile file = imageUpload("../../outside.jpg");

        String imageUrl = storageService.store(file);

        assertTrue(imageUrl.matches("images/[0-9a-fA-F-]{36}\\.png"));
        assertTrue(Files.exists(tempDirectory.resolve(imageUrl.substring("images/".length()))));
        try (var files = Files.list(tempDirectory)) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void storeRejectsNonImageContent() {
        MockMultipartFile file = new MockMultipartFile(
                "imagem", "picture.png", "image/png", "not an image".getBytes());

        assertThrows(IllegalArgumentException.class, () -> storageService.store(file));
    }

    @Test
    void storeRejectsImagesLargerThanTenMegabytes() {
        MockMultipartFile file = new MockMultipartFile(
                "imagem", "large.png", "image/png", new byte[10 * 1024 * 1024 + 1]);

        assertThrows(IllegalArgumentException.class, () -> storageService.store(file));
    }

    @Test
    void deleteManagedImageRemovesOnlyGeneratedImageNames() throws Exception {
        String imageUrl = storageService.store(imageUpload("demo.png"));
        Path storedFile = tempDirectory.resolve(imageUrl.substring("images/".length()));

        storageService.deleteManagedImage("images/../../outside.png");
        assertTrue(Files.exists(storedFile));

        storageService.deleteManagedImage(imageUrl);
        assertFalse(Files.exists(storedFile));
    }

    private MockMultipartFile imageUpload(String originalFilename) throws Exception {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        return new MockMultipartFile("imagem", originalFilename, "image/png", output.toByteArray());
    }
}
