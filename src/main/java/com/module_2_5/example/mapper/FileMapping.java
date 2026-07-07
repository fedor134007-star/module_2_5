package com.module_2_5.example.mapper;

import com.module_2_5.example.dto.FileDto;
import com.module_2_5.example.entity.FileEntity;
import com.module_2_5.example.entity.FileStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FileMapping {
    @Mapping(target = "fileContent", ignore = true)
    FileDto mapFile(FileEntity fileEntity);

    @Mapping(target = "id", ignore = true)
    FileEntity mapFile(FileDto fileDto);


    default FileStatus stringToStatus(String status) {
        return status != null ? FileStatus.valueOf(status) : null;
    }

    default String statusToString(FileStatus status) {
        return status != null ? status.name() : null;
    }
}
