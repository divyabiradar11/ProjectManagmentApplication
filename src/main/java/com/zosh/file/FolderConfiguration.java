package com.zosh.file;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class FolderConfiguration {

    @Value("${folder.user.image.path}")
    private String packageImagePath;
    @PostConstruct
    public void createFolders() {
        createFolder(packageImagePath);

    }
    private void createFolder(String folderPath) {
        File folder = new File(folderPath);
        if (!folder.exists()) {
            folder.mkdirs();
            System.err.println(folder.getName());
        }
    }

    public String resolveFolderPath(String folderName) {
        return switch (folderName.toLowerCase()) {
                case "profile_image" -> packageImagePath;

            default -> throw new IllegalArgumentException("Invalid folder name: " + folderName);
        };
    }
}
