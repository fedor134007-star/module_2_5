package com.module_2_5.example.repository;

import com.module_2_5.example.entity.FileEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;


public interface FileRepository extends R2dbcRepository<FileEntity, Long> {
}
