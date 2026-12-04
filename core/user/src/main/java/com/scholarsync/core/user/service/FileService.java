package com.scholarsync.core.user.service;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.scholarsync.core.user.client.ScholarshipClient;
import com.scholarsync.core.user.dto.server.ExtractedProfile;
import com.scholarsync.core.user.dto.server.MatchResponse;
import com.scholarsync.core.user.error.ErrorCode;
import com.scholarsync.core.user.error.exceptions.BaseException;
import com.scholarsync.core.user.repository.FileRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {
    private final FileRepository fileRepository;
    private final StorageService storageService;
    private final PdfParserService pdfParserService;
    private final ScholarshipClient scholarshipClient;

    public UUID handleUploadFile(UUID userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BaseException(ErrorCode.FILE_INVALID);
        }

        byte[] fileBytes = readBytes(file);
        if (!isValidPdf(fileBytes)) {
            throw new BaseException(ErrorCode.FILE_INVALID);
        }

        String fileHash = sha256Hex(fileBytes);

        UUID fileId = fileRepository.insertFileSeat(userId, fileHash)
                .orElseThrow(() -> new BaseException(ErrorCode.FILE_SAME_EXISTED));

        String objectKey = String.format("cvs/%s/%s.pdf", userId, fileId);
        boolean uploadedToStorage = false;

        try {
            storageService.uploadPdf(objectKey, fileBytes);
            uploadedToStorage = true;

            ExtractedProfile profile = pdfParserService.parse(fileBytes);
            String profileJson = profileToPdf(profile);

            int updatedRow = fileRepository.completeFile(userId, fileId, objectKey, profileJson);
            if (updatedRow == 0) {
                throw new IllegalStateException("File seat vanished before completion: " + fileId);
            }

            return fileId;
        } catch (RuntimeException ex) {
            rollbackUpload(userId, fileId, objectKey, uploadedToStorage);
            throw ex;
        }
    }

    public List<MatchResponse> matchScholarship(UUID userId, UUID id, int limit) {
        String json = fileRepository.getRawExtractedFile(userId, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CV profile not found"));

        ObjectMapper mapper = new ObjectMapper();
        ExtractedProfile profile = mapper.readValue(json, ExtractedProfile.class);
        return scholarshipClient.matchScholarships(profile, limit);
    }

    private void rollbackUpload(UUID userId, UUID fileId, String objectKey, boolean uploadedToStorage) {
        if (uploadedToStorage) {
            try {
                storageService.deleteFile(objectKey);
            } catch (Exception s3Ex) {
                log.error("[CLEANUP] Failed to delete orphaned object {}: {}", objectKey, s3Ex.getMessage());
            }
        }
        try {
            fileRepository.deleteFileSeat(userId, fileId);
        } catch (Exception dbEx) {
            log.error("[CLEANUP] Failed to delete orphaned DB seat {}: {}", fileId, dbEx.getMessage());
        }
    }

    private boolean isValidPdf(byte[] bytes) {
        return bytes != null && bytes.length >= 5
                && bytes[0] == 0x25 // %
                && bytes[1] == 0x50 // P
                && bytes[2] == 0x44 // D
                && bytes[3] == 0x46 // F
                && bytes[4] == 0x2D; // -
    }

    private String sha256Hex(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm not available");
        }
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new BaseException(ErrorCode.FILE_READ_BYTE);
        }
    }

    private String profileToPdf(ExtractedProfile profile) {
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(profile);
        return json;
    }
}
