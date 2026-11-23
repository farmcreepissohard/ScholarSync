package com.scholarsync.core.user.service;

import java.time.Duration;

public interface StorageService {
    void uploadPdf(String objectKey, byte[] fileBytes);

    String generateViewUrl(String objectKey, Duration expiry);

    void deleteFile(String objectKey);
}
