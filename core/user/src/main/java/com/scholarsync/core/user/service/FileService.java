package com.scholarsync.core.user.service;

import org.springframework.stereotype.Service;

import com.scholarsync.core.user.repository.FileRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {
    private final FileRepository fileRepository;
}
