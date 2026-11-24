package com.deliciastuty.backend.application.domain.ports.out;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageOutputPort {
    String saveProductImage(MultipartFile file);
    void deleteFileByUrl(String fileUrl);
}
