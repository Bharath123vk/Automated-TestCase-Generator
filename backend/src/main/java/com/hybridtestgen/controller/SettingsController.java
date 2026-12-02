package com.hybridtestgen.controller;

import com.hybridtestgen.model.LLMSettingsDto;
import com.hybridtestgen.service.TestGenerationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
@CrossOrigin(origins = "*")
public class SettingsController {

    private final TestGenerationService testGenerationService;

    public SettingsController(TestGenerationService testGenerationService) {
        this.testGenerationService = testGenerationService;
    }

    @GetMapping("/llm")
    public ResponseEntity<LLMSettingsDto> getLlmSettings() {
        return ResponseEntity.ok(testGenerationService.getSettings());
    }

    @PostMapping("/llm")
    public ResponseEntity<LLMSettingsDto> updateLlmSettings(@RequestBody LLMSettingsDto settings) {
        testGenerationService.updateSettings(settings);
        return ResponseEntity.ok(testGenerationService.getSettings());
    }
}
