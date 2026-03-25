package com.scaler.emailservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmailController {

    // for testing service after deplyment
    @GetMapping("/check_health")
    public String healthCheck() {
        return "Email Service is up and running!";
    }
}
