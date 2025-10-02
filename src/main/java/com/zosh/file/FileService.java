package com.zosh.file;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class FileService {

    @Autowired
    private FolderConfiguration folderConfig;
    public String uploadFile(MultipartFile file, String folderName) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // Resolve folder path dynamically
        String folderPath = folderConfig.resolveFolderPath(folderName);

        File dir = new File(folderPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // Unique file name with timestamp
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        String baseName = "file";
        if (originalFilename != null) {
            int dotIndex = originalFilename.lastIndexOf(".");
            if (dotIndex != -1) {
                baseName = originalFilename.substring(0, dotIndex);
                extension = originalFilename.substring(dotIndex);
            } else {
                baseName = originalFilename;
            }
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmssSSS").format(new Date());
        String uniqueFileName = baseName + "_" + timestamp + extension;

        File savedFile = new File(dir, uniqueFileName);
        file.transferTo(savedFile);

        return savedFile.getName();
    }

    public Resource fetchImage(String folderName, String fileName) {
        if (folderName == null || folderName.isBlank() || fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Folder name and file name must be provided.");
        }

        String folderPath =folderConfig.resolveFolderPath(folderName);

        File file = new File(folderPath, fileName);
        if (!file.exists()) {
            throw new RuntimeException("File not found: " + file.getAbsolutePath());
        }

        return new FileSystemResource(file);
    }

    public boolean deleteFile(String folderName, String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return false; // No file name provided
        }

        // Resolve actual folder path
        String folderPath = folderConfig.resolveFolderPath(folderName);

        File fileToDelete = new File(folderPath, fileName);

        return fileToDelete.exists() && fileToDelete.isFile() && fileToDelete.delete();
    }
}
