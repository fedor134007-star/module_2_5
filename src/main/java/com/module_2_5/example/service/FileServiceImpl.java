package com.module_2_5.example.service;

import com.module_2_5.example.dto.FileDto;
import com.module_2_5.example.dto.FileStatusUpdateDto;
import com.module_2_5.example.entity.EventStatus;
import com.module_2_5.example.entity.FileEntity;
import com.module_2_5.example.entity.FileStatus;
import com.module_2_5.example.mapper.FileMapping;
import com.module_2_5.example.repository.FileRepository;
import com.module_2_5.example.repository.s3.S3Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileRepository fileRepository;
    private final S3Repository s3Repository;
    private final FileMapping fileMapping;
    private final EventService eventService;


    @Override
    public Mono<FileDto> downloadFile(Long id) {

        Mono<FileEntity> fileEntity = fileRepository.findById(id);

        return fileEntity.flatMap(file ->
                s3Repository.downloadFile(file.getLocation())
                        .map(bytes -> {
                            FileDto fileDto = fileMapping.mapFile(file);
                            fileDto.setFileContent(bytes);
                            return fileDto;
                        })
        );
    }

    @Override
    public Flux<FileDto> getAllFiles() {
        return fileRepository.findAll().map(fileMapping::mapFile);
    }



    @Override
    public Mono<FileDto> uploadFile(Mono<FilePart> filePart, Long userId) {
        return filePart
                .flatMap(file -> {
                    String fileName = file.filename();
                    return DataBufferUtils.join(file.content())
                            .map(dataBuffer -> {
                                byte[] content = new byte[dataBuffer.readableByteCount()];
                                dataBuffer.read(content);
                                DataBufferUtils.release(dataBuffer);
                                return content;
                            })
                            .flatMap(content -> {
                                        return s3Repository.uploadFile(fileName, content);
                                    }
                            )
                            .flatMap(location -> {
                                FileEntity fileEntity = FileEntity.builder()
                                        .name(fileName)
                                        .location(location)
                                        .status(FileStatus.ACTIVE)
                                        .build();
                                return fileRepository.save(fileEntity);
                            });
                })
                .map(fileMapping::mapFile).doOnSuccess(el -> {
                    eventService.createEvent(el.getId(), userId)
                            .doOnSuccess(v -> log.info("Event creation completed"))
                            .doOnError(e -> log.error("Event creation failed", e))
                            .subscribe();
                });
    }


    @Override
    public Mono<FileDto> updateFile(FileStatusUpdateDto fileDto) {
        return fileRepository.findById(fileDto.getId())
                .flatMap(fileEntity -> {
                    fileEntity.setStatus(fileDto.getFileStatus());
                    return fileRepository.save(fileEntity);
                })
                .flatMap(savedFile -> {
                    EventStatus eventStatus = savedFile.getStatus() == FileStatus.ARCHIVED ?
                            EventStatus.DELETED :
                            EventStatus.UPDATED;
                    return eventService.updateEvent(eventStatus, savedFile.getId())
                            .thenReturn(savedFile);
                })
                .map(fileMapping::mapFile);
    }
}
