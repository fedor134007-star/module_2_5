package com.module_2_5.example.repository.s3;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import reactor.core.publisher.Mono;

import java.io.IOException;

@Slf4j
@Repository
@RequiredArgsConstructor
public class S3RepositoryImpl implements S3Repository {

    private final S3Client s3Client;

    @Value("${app.s3.bucket}")
    private String bucketName;

    @Value("${app.s3.folder}")
    private String folder;

    @Value("${app.s3.endpoint}")
    private String endpoint;

    @Override
    public Mono<String> uploadFile(String fileName, byte[] fileContent) {
        return Mono.fromCallable(() -> {
            String key = createKey(fileName);
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            s3Client.putObject(request, RequestBody.fromBytes(fileContent));
            return getFileUrl(fileName);
        });
    }

    @Override
    public Mono<byte[]> downloadFile(String location) {
        return Mono.fromCallable(() -> {
            String key = location.replace(endpoint + "/" + bucketName + "/", "");
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            return s3Client.getObject(request).readAllBytes();
        }).onErrorResume(e -> {
            log.error("Error downloading file: {}", e.getMessage());
            return Mono.empty();
        });
    }

    private String getFileUrl(String fileName) {
        return endpoint + "/" + bucketName + "/" + createKey(fileName);
    }

    private String createKey(String fileName) {
        return folder + "/" + fileName;
    }
}