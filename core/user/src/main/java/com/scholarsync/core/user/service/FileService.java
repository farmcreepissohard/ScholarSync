package com.scholarsync.core.user.service;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

import org.apache.logging.log4j.util.InternalException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.scholarsync.core.user.error.ErrorCode;
import com.scholarsync.core.user.error.exceptions.BaseException;
import com.scholarsync.core.user.repository.FileRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {
    private final FileRepository fileRepository;
    private final RustfsStorageService storageService;

    public void handleUploadFile(UUID userId, MultipartFile file) {
        try {
            byte[] fileBytes;
            fileBytes = file.getBytes();

            if (!isValidPdf(fileBytes)) {
                throw new BaseException(ErrorCode.FILE_INVALID);
            }

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String fileHash = HexFormat.of().formatHex(digest.digest(fileBytes));

            UUID fileId = fileRepository.insertFileSeat(userId, fileHash)
                    .orElseThrow(() -> new BaseException(ErrorCode.FILE_SAME_EXISTED));

            String objectKey = String.format("cvs/%s/%s.pdf", userId, fileId);
            storageService.uploadPdf(objectKey, fileBytes);

            int updatedRow = fileRepository.completeFile(userId, fileId, objectKey);
            if (updatedRow == 0) {
                throw new InternalException("Something went wrong, please try again later");
            }

        } catch (IOException exception) {
            throw new BaseException(ErrorCode.FILE_READ_BYTE);
        } catch (NoSuchAlgorithmException exception) {
            throw new BaseException(ErrorCode.FILE_ALGORITHM);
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
}
