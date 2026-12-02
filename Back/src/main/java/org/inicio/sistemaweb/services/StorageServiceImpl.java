package org.inicio.sistemaweb.services;

import com.azure.core.util.BinaryData;
import com.azure.core.util.Context;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.azure.storage.blob.models.ListBlobsOptions;
import com.azure.storage.blob.options.BlobParallelUploadOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

@Service
public class StorageServiceImpl implements StorageService {

    private final BlobContainerClient imagenes;
    private final BlobContainerClient plantillas;

    public StorageServiceImpl(BlobServiceClient blobServiceClient,
                              @Value("${azure.storage.container-imagenes}") String containerImagenes,
                              @Value("${azure.storage.container-plantillas}") String containerPlantillas) {
        this.imagenes = blobServiceClient.getBlobContainerClient(containerImagenes);
        this.plantillas = blobServiceClient.getBlobContainerClient(containerPlantillas);
    }

    @Override
    public String uploadFile(MultipartFile file, String fileName) {
        try {
            return upload(BinaryData.fromBytes(file.getBytes()), fileName);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo recibido", e);
        }
    }

    @Override
    public String uploadFile(File file, String fileName) {
        return upload(BinaryData.fromFile(file.toPath()), fileName);
    }

    @Override
    public void deleteFile(String fileName) {
        imagenes.getBlobClient(fileName).deleteIfExists();
    }

    @Override
    public List<String> listFiles(String prefix) {
        return imagenes.listBlobs(new ListBlobsOptions().setPrefix(prefix), null)
                .stream()
                .map(blob -> publicUrl(blob.getName()))
                .toList();
    }

    @Override
    public File downloadTemplate(String fileName) throws IOException {
        File file = File.createTempFile("plantilla", ".docx");
        plantillas.getBlobClient(fileName).downloadToFile(file.getAbsolutePath(), true);
        return file;
    }

    private String upload(BinaryData data, String fileName) {
        // Sin el tipo correcto, el navegador descargaría la imagen en vez de mostrarla
        String contentType = MediaTypeFactory.getMediaType(fileName)
                .orElse(MediaType.APPLICATION_OCTET_STREAM).toString();
        imagenes.getBlobClient(fileName).uploadWithResponse(
                new BlobParallelUploadOptions(data)
                        .setHeaders(new BlobHttpHeaders().setContentType(contentType)),
                null, Context.NONE);
        return publicUrl(fileName);
    }

    // getBlobUrl() convierte "/" en "%2F"; el resto del código espera la ruta con "/"
    private String publicUrl(String fileName) {
        return imagenes.getBlobContainerUrl() + "/" + fileName;
    }
}
