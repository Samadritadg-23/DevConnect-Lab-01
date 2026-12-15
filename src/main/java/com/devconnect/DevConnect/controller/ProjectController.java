package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProjectResponseDTO> getAllProjects() {
        return service.getAllProjects();
    }

    @GetMapping("/{id}")
    public ProjectResponseDTO getProjectById(@PathVariable Long id) {
        return service.getProjectById(id);
    }

    @GetMapping("/search")
    public List<ProjectResponseDTO> getProjectsBySkill(@RequestParam String skill) {
        return service.getProjectsBySkill(skill);
    }

    @GetMapping("/developers/{id}")
    public List<ProjectResponseDTO> getProjectsByDeveloperId(@PathVariable Long id) {
        return service.getProjectsByDeveloperId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponseDTO createProject(@Valid @RequestBody CreateProjectRequestDTO request) {
        return service.createProject(request);
    }

    @PutMapping("/{id}")
    public ProjectResponseDTO replaceProject(@PathVariable Long id, @Valid @RequestBody CreateProjectRequestDTO request) {
        return service.replaceProject(id, request);
    }

    @PatchMapping("/{id}")
    public ProjectResponseDTO updateProject(@PathVariable Long id, @Valid @RequestBody PatchProjectRequestDTO request) {
        return service.updateProject(id, request);
    }
}
