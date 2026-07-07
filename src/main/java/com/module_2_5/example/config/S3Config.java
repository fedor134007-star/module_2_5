package com.module_2_5.example.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;

@Configuration
@RequiredArgsConstructor
public class S3Config {
    private final S3Properties properties;

    @Bean
    public S3Client s3Client() {
        URI uri = URI.create(properties.getEndpoint());
        AwsBasicCredentials cred = AwsBasicCredentials.create(properties.getAccessKey(), properties.getSecretKey());
        StaticCredentialsProvider provider = StaticCredentialsProvider.create(cred);
        return S3Client.builder()
                .endpointOverride(uri)
                .credentialsProvider(provider)
                .region(Region.US_EAST_1)
                .forcePathStyle(true)
                .build();
    }
}
