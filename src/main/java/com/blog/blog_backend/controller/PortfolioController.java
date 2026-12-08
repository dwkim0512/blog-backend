package com.blog.blog_backend.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

@RestController
public class PortfolioController {
    private final Path currentPdf;

    public PortfolioController(@Value("${storage.location}") String storage) {
        this.currentPdf = Path.of(storage, "portfolio", "current.pdf");
    }

    @GetMapping("/api/portfolio/pdf")
    public ResponseEntity<byte[]> getPdf() throws IOException {
        try {
            byte[] pdf = Files.readAllBytes(currentPdf);
            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);
        } catch (NoSuchFileException missing) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .cacheControl(CacheControl.noStore())
                    .build();
        }
    }
}
