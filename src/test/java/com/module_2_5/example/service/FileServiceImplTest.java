package com.module_2_5.example.service;

import com.module_2_5.example.dto.FileDto;
import com.module_2_5.example.dto.FileStatusUpdateDto;
import com.module_2_5.example.entity.EventEntity;
import com.module_2_5.example.entity.EventStatus;
import com.module_2_5.example.entity.FileEntity;
import com.module_2_5.example.entity.FileStatus;
import com.module_2_5.example.mapper.FileMapping;
import com.module_2_5.example.repository.FileRepository;
import com.module_2_5.example.repository.s3.S3Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileServiceImplTest {

    @Mock
    private FileRepository fileRepository;

    @Mock
    private S3Repository s3Repository;

    @Mock
    private FileMapping fileMapping;

    @Mock
    private EventService eventService;

    @InjectMocks
    private FileServiceImpl fileService;

    private FileEntity testFileEntity;
    private FileDto testFileDto;

    @BeforeEach
    void setUp() {
        testFileEntity = FileEntity.builder()
                .id(1L)
                .name("test.txt")
                .location("s3://bucket/test.txt")
                .status(FileStatus.ACTIVE)
                .build();

        testFileDto = FileDto.builder()
                .id(1L)
                .name("test.txt")
                .location("s3://bucket/test.txt")
                .status("ACTIVE")
                .build();
    }

    @Test
    void downloadFile_ShouldReturnFileWithContent() {
        byte[] content = "file content".getBytes();

        when(fileRepository.findById(1L)).thenReturn(Mono.just(testFileEntity));
        when(s3Repository.downloadFile("s3://bucket/test.txt")).thenReturn(Mono.just(content));
        when(fileMapping.mapFile(testFileEntity)).thenReturn(testFileDto);

        Mono<FileDto> result = fileService.downloadFile(1L);

        StepVerifier.create(result)
                .expectNextMatches(dto ->
                        dto.getId() == 1L &&
                                dto.getName().equals("test.txt") &&
                                dto.getFileContent() == content)
                .verifyComplete();

        System.out.println("✓ downloadFile возвращает файл с контентом!");
    }

    @Test
    void downloadFile_ShouldReturnEmptyWhenNotFound() {
        when(fileRepository.findById(999L)).thenReturn(Mono.empty());

        Mono<FileDto> result = fileService.downloadFile(999L);

        StepVerifier.create(result)
                .verifyComplete();

        verify(s3Repository, never()).downloadFile(anyString());
        System.out.println("✓ downloadFile возвращает пусто если файл не найден!");
    }

    @Test
    void downloadFile_ShouldHandleS3Error() {
        when(fileRepository.findById(1L)).thenReturn(Mono.just(testFileEntity));
        when(s3Repository.downloadFile(anyString()))
                .thenReturn(Mono.error(new RuntimeException("S3 error")));

        Mono<FileDto> result = fileService.downloadFile(1L);

        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();

        System.out.println("✓ downloadFile обрабатывает ошибки S3!");
    }

    @Test
    void getAllFiles_ShouldReturnAllFiles() {
        FileEntity file2 = FileEntity.builder()
                .id(2L).name("file2.txt")
                .location("s3://bucket/file2.txt")
                .status(FileStatus.ARCHIVED)
                .build();
        FileDto fileDto2 = FileDto.builder()
                .id(2L).name("file2.txt")
                .location("s3://bucket/file2.txt")
                .status("ARCHIVED")
                .build();

        when(fileRepository.findAll()).thenReturn(Flux.just(testFileEntity, file2));
        when(fileMapping.mapFile(testFileEntity)).thenReturn(testFileDto);
        when(fileMapping.mapFile(file2)).thenReturn(fileDto2);

        Flux<FileDto> result = fileService.getAllFiles();

        StepVerifier.create(result)
                .expectNextCount(2)
                .verifyComplete();

        System.out.println("✓ getAllFiles возвращает все файлы!");
    }

    @Test
    void getAllFiles_ShouldReturnEmpty() {
        when(fileRepository.findAll()).thenReturn(Flux.empty());

        Flux<FileDto> result = fileService.getAllFiles();

        StepVerifier.create(result)
                .verifyComplete();

        System.out.println("✓ getAllFiles возвращает пустой поток!");
    }

    @Test
    void uploadFile_ShouldUploadAndSaveFile() {
        byte[] content = "upload content".getBytes();
        DataBuffer dataBuffer = new DefaultDataBufferFactory().wrap(content);

        FilePart filePart = mock(FilePart.class);
        when(filePart.filename()).thenReturn("upload.txt");
        when(filePart.content()).thenReturn(Flux.just(dataBuffer));

        when(s3Repository.uploadFile(eq("upload.txt"), any(byte[].class)))
                .thenReturn(Mono.just("s3://bucket/upload.txt"));
        when(fileRepository.save(any(FileEntity.class))).thenReturn(Mono.just(testFileEntity));
        when(fileMapping.mapFile(testFileEntity)).thenReturn(testFileDto);
        when(eventService.createEvent(anyLong(), anyLong())).thenReturn(Mono.empty());

        Mono<FileDto> result = fileService.uploadFile(Mono.just(filePart), 200L);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.getId() == 1L)
                .verifyComplete();

        verify(s3Repository).uploadFile(eq("upload.txt"), any(byte[].class));
        verify(fileRepository).save(any(FileEntity.class));
        System.out.println("✓ uploadFile загружает и сохраняет файл!");
    }

    @Test
    void uploadFile_ShouldHandleS3UploadError() {
        DataBuffer dataBuffer = new DefaultDataBufferFactory().wrap("content".getBytes());

        FilePart filePart = mock(FilePart.class);
        when(filePart.filename()).thenReturn("error.txt");
        when(filePart.content()).thenReturn(Flux.just(dataBuffer));

        when(s3Repository.uploadFile(anyString(), any(byte[].class)))
                .thenReturn(Mono.error(new RuntimeException("Upload failed")));

        Mono<FileDto> result = fileService.uploadFile(Mono.just(filePart), 200L);

        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();

        System.out.println("✓ uploadFile обрабатывает ошибки загрузки в S3!");
    }

    @Test
    void updateFile_ShouldUpdateToArchived() {
        FileStatusUpdateDto updateDto = new FileStatusUpdateDto();
        updateDto.setId(1L);
        updateDto.setStatus("ARCHIVED");

        FileEntity archivedFile = testFileEntity.toBuilder()
                .status(FileStatus.ARCHIVED)
                .build();

        when(fileRepository.findById(1L)).thenReturn(Mono.just(testFileEntity));
        when(fileRepository.save(any(FileEntity.class))).thenReturn(Mono.just(archivedFile));
        when(eventService.updateEvent(EventStatus.DELETED, 1L))
                .thenReturn(Mono.just(EventEntity.builder().status(EventStatus.DELETED).build()));
        when(fileMapping.mapFile(archivedFile)).thenReturn(testFileDto);

        Mono<FileDto> result = fileService.updateFile(updateDto);

        StepVerifier.create(result)
                .expectNextMatches(dto -> dto.getId() == 1L)
                .verifyComplete();

        verify(eventService).updateEvent(EventStatus.DELETED, 1L);
        System.out.println("✓ updateFile архивирует файл (DELETED event)!");
    }

    @Test
    void updateFile_ShouldUpdateToActive() {
        FileStatusUpdateDto updateDto = new FileStatusUpdateDto();
        updateDto.setId(1L);
        updateDto.setStatus("ACTIVE");

        FileEntity activeFile = testFileEntity.toBuilder()
                .status(FileStatus.ACTIVE)
                .build();

        when(fileRepository.findById(1L)).thenReturn(Mono.just(testFileEntity));
        when(fileRepository.save(any(FileEntity.class))).thenReturn(Mono.just(activeFile));
        when(eventService.updateEvent(EventStatus.UPDATED, 1L))
                .thenReturn(Mono.just(EventEntity.builder().status(EventStatus.UPDATED).build()));
        when(fileMapping.mapFile(activeFile)).thenReturn(testFileDto);

        Mono<FileDto> result = fileService.updateFile(updateDto);

        StepVerifier.create(result)
                .expectNextCount(1)
                .verifyComplete();

        verify(eventService).updateEvent(EventStatus.UPDATED, 1L);
        System.out.println("✓ updateFile обновляет файл (UPDATED event)!");
    }

    @Test
    void updateFile_ShouldHandleNotFound() {
        FileStatusUpdateDto updateDto = new FileStatusUpdateDto();
        updateDto.setId(999L);
        updateDto.setStatus("ACTIVE");

        when(fileRepository.findById(999L)).thenReturn(Mono.empty());

        Mono<FileDto> result = fileService.updateFile(updateDto);

        StepVerifier.create(result)
                .verifyComplete();

        verify(fileRepository).findById(999L);
        verify(fileRepository, never()).save(any());
        System.out.println("✓ updateFile возвращает пусто если файл не найден!");
    }

    @Test
    void updateFile_ShouldHandleEventServiceError() {
        FileStatusUpdateDto updateDto = new FileStatusUpdateDto();
        updateDto.setId(1L);
        updateDto.setStatus("ACTIVE");

        FileEntity updatedFile = testFileEntity.toBuilder()
                .status(FileStatus.ACTIVE)
                .build();

        when(fileRepository.findById(1L)).thenReturn(Mono.just(testFileEntity));
        when(fileRepository.save(any(FileEntity.class))).thenReturn(Mono.just(updatedFile));
        when(eventService.updateEvent(any(), anyLong()))
                .thenReturn(Mono.error(new RuntimeException("Event error")));

        Mono<FileDto> result = fileService.updateFile(updateDto);

        StepVerifier.create(result)
                .expectError(RuntimeException.class)
                .verify();

        System.out.println("✓ updateFile обрабатывает ошибки EventService!");
    }
}