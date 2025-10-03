package com.aegisq.controller;

import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@RestController
@RequestMapping("/api")
public class AuthTestController {

    @GetMapping("/public/test")
    public String publicTest() {
        return "Public endpoint is working!";
    }

    @GetMapping("/secure/test")
    public String secureTest(Principal principal) {
        return "Secure endpoint is working! Logged in as: " + principal.getName();
    }
}
