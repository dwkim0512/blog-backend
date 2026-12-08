package com.blog.blog_backend.controller;

import com.blog.blog_backend.util.AuthUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Locale;
import java.util.Map;

@RestController
public class AdminPortfolioController {
    private final AuthUtil auth;
    private final Path directory;

    public AdminPortfolioController(AuthUtil auth, @Value("${storage.location}") String storage) {
        this.auth = auth;
        this.directory = Path.of(storage, "portfolio");
    }

    @PutMapping(value = "/api/admin/portfolio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request)
            throws IOException {
        if (!auth.isAuthenticatedAdmin(request)) {
            return ResponseEntity.status(403).body(Map.of("error", "관리자 권한이 필요합니다."));
        }
        String name = file.getOriginalFilename();
        if (file.getSize() > 10L * 1024 * 1024) {
            return ResponseEntity.status(413).body(Map.of("error", "10MB 이하의 파일만 업로드 가능합니다."));
        }
        if (file.isEmpty() || name == null || !name.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            return ResponseEntity.badRequest().body(Map.of("error", "PDF 파일을 선택하세요."));
        }
        byte[] bytes = file.getBytes();
        int pages;
        try (PDDocument document = Loader.loadPDF(bytes)) {
            pages = document.getNumberOfPages();
            if (document.isEncrypted() || pages < 1) {
                return ResponseEntity.badRequest().body(Map.of("error", "암호가 없고 한 페이지 이상인 PDF가 필요합니다."));
            }
        } catch (IOException invalidPdf) {
            return ResponseEntity.badRequest().body(Map.of("error", "PDF를 열 수 없습니다."));
        }
        Files.createDirectories(directory);
        Path pending = Files.createTempFile(directory, "upload-", ".tmp");
        try {
            Files.write(pending, bytes);
            Files.move(pending, directory.resolve("current.pdf"),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(pending);
        }
        return ResponseEntity.ok(Map.of("filename", name, "pageCount", pages));
    }
}
