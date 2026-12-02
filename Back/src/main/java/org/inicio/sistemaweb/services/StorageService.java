package org.inicio.sistemaweb.services;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

public interface StorageService {

    String uploadFile(MultipartFile file, String fileName);

    String uploadFile(File file, String fileName);

    List<String> listFiles(String prefix);

    void deleteFile(String fileName);

    /** Descarga una plantilla de reporte a un archivo temporal. */
    File downloadTemplate(String fileName) throws IOException;
}
