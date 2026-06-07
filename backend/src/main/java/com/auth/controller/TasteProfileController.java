package com.auth.controller;

import com.auth.service.TasteProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class TasteProfileController {

    @Autowired
    private TasteProfileService tasteProfileService;

    @GetMapping("/{userId}/taste-profile")
    public ResponseEntity<Map<String, Object>> getTasteProfile(@PathVariable Long userId) {
        Map<String, Object> profile = tasteProfileService.getTasteProfile(userId);
        if (profile.containsKey("error")) {
            return ResponseEntity.badRequest().body(profile);
        }
        return ResponseEntity.ok(profile);
    }
}
