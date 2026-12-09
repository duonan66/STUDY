package com.learnpath.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class FileUploadUtil {

    @Value("${upload-path}")
    private String uploadPath;

    private static final Map<String, String> TYPE_DIR_MAP = new HashMap<>();
    private static final Set<String> IMAGE_EXT = new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "gif", "webp"));
    private static final Set<String> VIDEO_EXT = new HashSet<>(Arrays.asList("mp4", "avi", "mov"));
    private static final Set<String> DOC_EXT = new HashSet<>(Arrays.asList("pdf", "doc", "docx", "xls", "xlsx"));

    public String upload(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        String subDir = getSubDir(ext);
        String newFileName = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", new Random().nextInt(10000)) + "." + ext;
        Path basePath = Paths.get(System.getProperty("user.dir"), "..", "upload").normalize();
        Path targetDir = basePath.resolve(subDir);
        if (!Files.exists(targetDir)) {
            Files.createDirectories(targetDir);
        }
        Path targetFile = targetDir.resolve(newFileName);
        file.transferTo(targetFile.toFile());
        return "/upload/" + subDir + "/" + newFileName;
    }

    private String getSubDir(String ext) {
        if (IMAGE_EXT.contains(ext)) return "images";
        if (VIDEO_EXT.contains(ext)) return "videos";
        if (DOC_EXT.contains(ext)) return "files";
        return "archives";
    }
}
