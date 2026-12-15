package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService service;

    public DeveloperController(DeveloperService service) {
        this.service = service;
    }

    @GetMapping
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return service.getAllDevelopers();
    }

    @GetMapping("/{id}")
    public DeveloperResponseDTO getDeveloperById(@PathVariable Long id) {
        return service.getDeveloperById(id);
    }

    @GetMapping("/search")
    public List<DeveloperResponseDTO> getDevelopersBySkill(@RequestParam String skill) {
        return service.getDevelopersBySkill(skill);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeveloperResponseDTO createDeveloper(@Valid @RequestBody CreateDeveloperRequestDTO request) {
        return service.createDeveloper(request);
    }

    @PutMapping("/{id}")
    public DeveloperResponseDTO replaceDeveloper(@PathVariable Long id, @Valid @RequestBody CreateDeveloperRequestDTO request) {
        return service.replaceDeveloper(id, request);
    }

    @PatchMapping("/{id}")
    public DeveloperResponseDTO updateDeveloper(@PathVariable Long id, @Valid @RequestBody PatchDeveloperRequestDTO request) {
        return service.updateDeveloper(id, request);
    }
}
