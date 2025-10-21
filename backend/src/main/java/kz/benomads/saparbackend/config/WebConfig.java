package kz.benomads.saparbackend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Get the absolute path of the project for uploads
        String baseDir = System.getProperty("user.dir");
        
        // Main uploads directory
        Path uploadDir = Paths.get(baseDir, "uploads");
        String uploadPath = uploadDir.toFile().getAbsolutePath();
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath + File.separator);
                
        // Profile photos directory
        Path profilePhotosDir = Paths.get(baseDir, "uploads", "profile_photos");
        String profilePhotosPath = profilePhotosDir.toFile().getAbsolutePath();
        
        registry.addResourceHandler("/uploads/profile_photos/**")
                .addResourceLocations("file:" + profilePhotosPath + File.separator);
                
        // Trip photos directory
        Path tripPhotosDir = Paths.get(baseDir, "uploads", "trips");
        String tripPhotosPath = tripPhotosDir.toFile().getAbsolutePath();
        
        registry.addResourceHandler("/uploads/trips/**")
                .addResourceLocations("file:" + tripPhotosPath + File.separator);
        
        // Create directories if they don't exist
        createDirectoryIfNotExists(uploadDir.toFile());
        createDirectoryIfNotExists(profilePhotosDir.toFile());
        createDirectoryIfNotExists(tripPhotosDir.toFile());
    }
    
    private void createDirectoryIfNotExists(File directory) {
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }
}
