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
        // Mengarahkan URL /uploads/** langsung ke folder fisik uploads/ di root proyek
        Path uploadDir = Paths.get("uploads");
        String uploadPath = uploadDir.toFile().getAbsolutePath();

        // URL /uploads/** dilayani dari dua lokasi:
        // 1) folder fisik uploads/ di root proyek (hasil upload pengguna)
        // 2) classpath:/static/uploads/ (gambar contoh/dummy yang ikut di dalam aplikasi)
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath + "/", "classpath:/static/uploads/");
    }
}