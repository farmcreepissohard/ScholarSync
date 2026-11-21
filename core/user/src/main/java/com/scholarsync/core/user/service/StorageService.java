package com.scholarsync.core.user.service;

import java.time.Duration;

import org.springframework.stereotype.Service;

@Service
public interface StorageService {
    void uploadPdf(String objectKey, byte[] fileBytes);

    String generateViewUrl(String objectKey, Duration expiry);

    public void deleteFile(String objectKey);
}
