package com.pluribus.iwms.common.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/public/ping")
    public String publicPing() {
        return "public ok";
    }

    @GetMapping("/api/test/secure-ping")
    public String securePing() {
        return "secure ok";
    }
}