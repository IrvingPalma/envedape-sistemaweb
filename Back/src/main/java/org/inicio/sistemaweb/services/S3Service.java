package org.inicio.sistemaweb.services;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

public interface S3Service {

    String uploadFile(MultipartFile file, String fileName);
    List<String> listFiles(String prefix);
    void deleteFile(String fileName);
     File convertMultiPartFileToFile(MultipartFile file);
    String uploadFile(File file, String fileName);
    File downloadFile(String fileName) throws IOException ;
    void createFolder(String folderName);
}
