package org.inicio.sistemaweb.controllers;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/imagenes")
public class ImagenController {

    private final AmazonS3 s3client;
    private final String bucketName = "sistemawebvedas";

    // Constructor con la inyección de la dependencia de AmazonS3
    public ImagenController(AmazonS3 s3client) {
        this.s3client = s3client;
    }

    // Endpoint para obtener imágenes de inspectores
    @GetMapping("/inspectores")
    public List<String> listarImagenesInspectores() {
        return listarImagenes("inspectores/");
    }

    // Endpoint para obtener imágenes de embarcaciones
    @GetMapping("/embarcaciones")
    public List<String> listarImagenesEmbarcaciones() {
        return listarImagenes("embarcaciones/");
    }

    // Método para listar imágenes según el prefijo
    private List<String> listarImagenes(String prefix) {
        List<String> urls = new ArrayList<>();
        ListObjectsV2Request req = new ListObjectsV2Request().withBucketName(bucketName).withPrefix(prefix);
        ListObjectsV2Result result;
        do {
            result = s3client.listObjectsV2(req);
            for (S3ObjectSummary objectSummary : result.getObjectSummaries()) {
                String url = "https://" + bucketName + ".s3.amazonaws.com/" + objectSummary.getKey();
                urls.add(url);
            }
            req.setContinuationToken(result.getNextContinuationToken());
        } while (result.isTruncated());
        return urls;
    }

    public String uploadFile(MultipartFile file) {
        File fileObj = convertMultiPartFileToFile(file);
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        s3client.putObject(new PutObjectRequest(bucketName, fileName, fileObj)
                .withCannedAcl(CannedAccessControlList.PublicRead));
        fileObj.delete();
        return s3client.getUrl(bucketName, fileName).toString();
    }

    private File convertMultiPartFileToFile(MultipartFile file) {
        File convertedFile = new File(file.getOriginalFilename());
        try (FileOutputStream fos = new FileOutputStream(convertedFile)) {
            fos.write(file.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return convertedFile;
    }



}
