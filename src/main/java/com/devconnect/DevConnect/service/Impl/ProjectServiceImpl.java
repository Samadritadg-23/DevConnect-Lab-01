package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projects;
    private final DeveloperRepository developers;
    private final SkillService skills;

    public ProjectServiceImpl(ProjectRepository projects, DeveloperRepository developers,
                              SkillService skills) {
        this.projects = projects;
        this.developers = developers;
        this.skills = skills;
    }

    private Project findProject(Long id) {
        return projects.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloper(Long id) {
        return developers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private ProjectResponseDTO toDTO(Project p) {
        List<String> stack = p.getTechStack().stream().map(Skill::getName).sorted().toList();
        return new ProjectResponseDTO(p.getProjectId(), p.getProjectTitle(), p.getDescription(),
                p.getOwner().getDeveloperId(), p.getGithubUrl(), stack, p.getCreatedAt());
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projects.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return toDTO(findProject(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projects.getProjectsBySkill(skill.trim()).stream().map(this::toDTO).toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        findDeveloper(id);
        return projects.getProjectsByDeveloperId(id).stream().map(this::toDTO).toList();
    }

    private ProjectResponseDTO saveDetails(Project p, CreateProjectRequestDTO request) {
        p.setOwner(findDeveloper(request.ownerId()));
        p.setProjectTitle(request.projectTitle());
        p.setDescription(request.description());
        p.setGithubUrl(request.githubUrl());
        p.setTechStack(skills.findSkills(request.skillIds()));
        return toDTO(projects.saveAndFlush(p));
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        return saveDetails(new Project(), request);
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, CreateProjectRequestDTO request) {
        return saveDetails(findProject(id), request);
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project p = findProject(id);
        if (request.ownerId() != null) p.setOwner(findDeveloper(request.ownerId()));
        if (request.projectTitle() != null) p.setProjectTitle(request.projectTitle());
        if (request.description() != null) p.setDescription(request.description());
        if (request.githubUrl() != null) p.setGithubUrl(request.githubUrl());
        if (request.skillIds() != null) p.setTechStack(skills.findSkills(request.skillIds()));
        return toDTO(projects.saveAndFlush(p));
    }
}
