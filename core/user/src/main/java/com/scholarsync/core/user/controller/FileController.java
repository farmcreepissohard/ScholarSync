package com.scholarsync.core.user.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.scholarsync.core.user.dto.server.AuthPrinciple;
import com.scholarsync.core.user.service.FileService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("api/v1/file")
@RequiredArgsConstructor
@Slf4j
public class FileController {
    private final FileService fileService;

    @PostMapping("/")
    public void postMethodName(
            @AuthenticationPrincipal AuthPrinciple currentUser,
            @RequestParam("file") MultipartFile file) {

        fileService.handleUploadFile(currentUser.userId(), file);
    }

}
