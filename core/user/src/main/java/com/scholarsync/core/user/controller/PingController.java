package com.scholarsync.core.user.controller;

import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequiredArgsConstructor
public class PingController {

    @GetMapping("/ping")
    public String ping() {
        return "pong\n";
    }

}
