package tubes_recipe_sharing.config;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Mengarahkan URL /uploads/** ke dua lokasi:
        // 1. folder fisik uploads/ di root proyek (hasil upload pengguna lewat dashboard)
        // 2. classpath:/static/uploads/ (foto contoh bawaan aplikasi, mis. uploads/recipes/*.jpg)
        Path uploadDir = Paths.get("uploads");
        String uploadPath = uploadDir.toFile().getAbsolutePath();

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(
                        "file:" + uploadPath + "/",
                        "classpath:/static/uploads/"
                );
    }
}