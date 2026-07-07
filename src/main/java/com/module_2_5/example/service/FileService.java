package com.module_2_5.example.service;

import com.module_2_5.example.dto.FileDto;
import com.module_2_5.example.dto.FileStatusUpdateDto;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface FileService {
    Mono<FileDto> downloadFile(Long id);

    Flux<FileDto> getAllFiles();

    Mono<FileDto> uploadFile(Mono<FilePart>  filePert, Long userId);

    Mono<FileDto> updateFile(FileStatusUpdateDto fileDto) ;

}
