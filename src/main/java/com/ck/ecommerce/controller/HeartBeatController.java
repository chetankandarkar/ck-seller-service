package com.ck.ecommerce.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@RestController
public class HeartBeatController {

    private static final Logger log = LoggerFactory.getLogger(HeartBeatController.class);

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("ddMMyyHHmmss");

    @PostMapping("/heartbeat")
    public String heartbeat(@RequestBody String payload) {

        log.info("Heartbeat Received: {}", payload);

        String currentTimestamp = LocalDateTime.now(ZoneId.of("Asia/Kolkata")).format(FORMATTER);

        return currentTimestamp;
    }
}