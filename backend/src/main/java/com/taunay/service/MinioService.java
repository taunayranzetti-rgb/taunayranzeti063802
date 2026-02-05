package com.taunay.service;

import io.minio.*;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class MinioService {

    private final MinioClient minioClient;
    private final MinioClient presignedClient;

    @Value("${minio.bucket}")
    private String bucketName;

    public MinioService(
            MinioClient minioClient,
            @Value("${minio.public-url}") String publicUrl,
            @Value("${minio.access-key}") String accessKey,
            @Value("${minio.secret-key}") String secretKey) {
        this.minioClient = minioClient;
        // Separate client for presigned URLs using public endpoint
        this.presignedClient = MinioClient.builder()
                .endpoint(publicUrl)
                .credentials(accessKey, secretKey)
                .build();
    }

    @PostConstruct
    public void init() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("Bucket '{}' criado com sucesso", bucketName);
            }
        } catch (Exception e) {
            log.error("Erro ao verificar/criar bucket: {}", e.getMessage());
        }
    }

    public String upload(MultipartFile file, Long albumId) {
        try {
            String extension = getExtension(file.getOriginalFilename());
            String objectKey = String.format("%d/%s.%s", albumId, UUID.randomUUID(), extension);

            InputStream inputStream = file.getInputStream();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            return objectKey;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao fazer upload do arquivo: " + e.getMessage());
        }
    }

    public String getPresignedUrl(String objectKey) {
        try {
            // Use presignedClient (configured with public URL) for browser-accessible URLs
            return presignedClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectKey)
                            .expiry(30, TimeUnit.MINUTES)
                            .build());
        } catch (Exception e) {
            log.error("Erro ao gerar presigned URL: {}", e.getMessage());
            throw new RuntimeException("Erro ao gerar URL da imagem: " + e.getMessage());
        }
    }

    public void delete(String objectKey) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectKey)
                    .build());
        } catch (Exception e) {
            throw new RuntimeException("Erro ao deletar arquivo: " + e.getMessage());
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "jpg";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}
