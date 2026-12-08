package com.blog.blog_backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class PortfolioControllerTests {
    @TempDir
    static Path storage;

    @DynamicPropertySource
    static void configureStorage(DynamicPropertyRegistry registry) {
        registry.add("storage.location", storage::toString);
    }

    @Autowired
    MockMvc mvc;

    @Test
    void anonymousReaderSeesLatestPublishedBytes() throws Exception {
        mvc.perform(get("/api/portfolio/pdf"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Cache-Control", "no-store"));

        Path pdf = Files.createDirectories(storage.resolve("portfolio")).resolve("current.pdf");
        for (String version : new String[]{"first", "replacement"}) {
            Files.writeString(pdf, version);
            mvc.perform(get("/api/portfolio/pdf"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType("application/pdf"))
                    .andExpect(header().string("Cache-Control", "no-store"))
                    .andExpect(content().string(version));
        }
    }
}
