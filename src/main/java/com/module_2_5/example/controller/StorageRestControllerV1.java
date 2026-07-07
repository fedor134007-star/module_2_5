package com.module_2_5.example.controller;


import com.module_2_5.example.dto.FileDto;
import com.module_2_5.example.dto.FileStatusUpdateDto;
import com.module_2_5.example.security.CustomPrincipal;
import com.module_2_5.example.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/storage")
public class StorageRestControllerV1 {

    private final FileService fileService;

    // все
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MODERATOR')")
    public Mono<FileDto> downloadFile(@PathVariable Long id) {
        return fileService.downloadFile(id);
    }

    // только модератор или админ
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MODERATOR')")
    public Flux<FileDto> findAllFiles(Authentication authentication) {
        return fileService.getAllFiles();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'MODERATOR')")
    public Mono<FileDto> uploadFile(@RequestPart("file") Mono<FilePart> filePart, Authentication authentication) {
        CustomPrincipal principal = (CustomPrincipal) authentication.getPrincipal();

        assert principal != null;
        return fileService.uploadFile(filePart, principal.getId());
    }

    // только модератор или админ
    @PatchMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Mono<FileDto> updateFife(@RequestBody FileStatusUpdateDto dto) {
        return fileService.updateFile(dto);
    }
}
