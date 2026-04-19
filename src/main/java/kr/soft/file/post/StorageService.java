package kr.soft.file.post;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class StorageService {

    private final Path uploadPath;

    public StorageService(@Value("${file.upload-dir}") String uploadDir) throws IOException {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadPath);
    }

    public FileInfo store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String ext = "";

        int idx = originalFileName.lastIndexOf(".");
        if (idx != -1) {
            ext = originalFileName.substring(idx);
        }

        String storedFileName = UUID.randomUUID() + ext;
        Path targetPath = this.uploadPath.resolve(storedFileName);

        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        return new FileInfo(originalFileName, storedFileName);
    }

    public Resource loadAsResource(String storedFileName) throws MalformedURLException {
        Path filePath = uploadPath.resolve(storedFileName).normalize();
        return new UrlResource(filePath.toUri());
    }

    public static class FileInfo {
        private final String originalFileName;
        private final String storedFileName;

        public FileInfo(String originalFileName, String storedFileName) {
            this.originalFileName = originalFileName;
            this.storedFileName = storedFileName;
        }

        public String getOriginalFileName() {
            return originalFileName;
        }

        public String getStoredFileName() {
            return storedFileName;
        }
    }
}