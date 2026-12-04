package com.scholarsync.core.user.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.scholarsync.core.user.dto.server.AuthPrinciple;
import com.scholarsync.core.user.dto.server.MatchResponse;
import com.scholarsync.core.user.service.FileService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("api/v1/files")
@RequiredArgsConstructor
@Slf4j
public class FileController {
    private final FileService fileService;

    @PostMapping("")
    @ResponseStatus(HttpStatus.CREATED)
    public String uploadFile(
            @AuthenticationPrincipal AuthPrinciple currentUser,
            @RequestParam("file") MultipartFile file) {

        return fileService.handleUploadFile(currentUser.userId(), file).toString();
    }

    @GetMapping("/{id}/matches")
    public List<MatchResponse> matchProfileScholarship(
            @AuthenticationPrincipal AuthPrinciple currentUser,
            @PathVariable UUID id,
            @RequestParam(defaultValue = "20") int limit) {
        return fileService.matchScholarship(currentUser.userId(), id, limit);
    }

}
