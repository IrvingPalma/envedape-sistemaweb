package org.inicio.sistemaweb.services;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.*;
import org.inicio.sistemaweb.services.S3Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@Service
public class S3ServiceImpl implements S3Service {

    @Autowired
    private AmazonS3 s3client;

    @Value("${s3.bucketName}")
    private String bucketName;
    @Override
    public String uploadFile(MultipartFile file, String fileName) {
        File fileObj = convertMultiPartFileToFile(file);
        s3client.putObject(new PutObjectRequest(bucketName, fileName, fileObj));
        fileObj.delete();
        return s3client.getUrl(bucketName, fileName).toString();
    }
    @Override
    public String uploadFile(File file, String fileName) {
        s3client.putObject(new PutObjectRequest(bucketName, fileName, file));
        return s3client.getUrl(bucketName, fileName).toString();
    }
    @Override
    public void deleteFile(String fileName) {
        s3client.deleteObject(new DeleteObjectRequest(bucketName, fileName));
    }

    @Override
    public List<String> listFiles(String prefix) {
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

    @Override
    public File convertMultiPartFileToFile(MultipartFile file) {
        File convertedFile = new File(file.getOriginalFilename());
        try (FileOutputStream fos = new FileOutputStream(convertedFile)) {
            fos.write(file.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return convertedFile;
    }
    @Override
    public File downloadFile(String fileName) throws IOException {
        S3Object s3object = s3client.getObject(new GetObjectRequest(bucketName, fileName));
        InputStream inputStream = s3object.getObjectContent();
        File file = File.createTempFile("temp", ".docx");
        Files.copy(inputStream, file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        return file;
    }

    @Override
    public void createFolder(String folderName) {
        // Crear un archivo vacío
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(0);
        InputStream emptyContent = new ByteArrayInputStream(new byte[0]);

        // Crear la carpeta en S3
        PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, folderName + "/", emptyContent, metadata);
        s3client.putObject(putObjectRequest);
    }


}
