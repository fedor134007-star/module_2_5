package com.module_2_5.example.repository.s3;

import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

public interface S3Repository {
    Mono<String> uploadFile(String fileName, byte[] fileContent);

    Mono<byte[]> downloadFile(String location) ;
}
