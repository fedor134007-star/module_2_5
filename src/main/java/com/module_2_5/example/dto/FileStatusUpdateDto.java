package com.module_2_5.example.dto;

import com.module_2_5.example.entity.FileStatus;
import lombok.Data;

@Data
public class FileStatusUpdateDto {
    private Long id;
    private String status;

    public FileStatus getFileStatus() {
        return FileStatus.valueOf(status);
    }
}
