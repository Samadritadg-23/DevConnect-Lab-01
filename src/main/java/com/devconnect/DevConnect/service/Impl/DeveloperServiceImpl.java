package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developers;
    private final SkillService skills;

    public DeveloperServiceImpl(DeveloperRepository developers, SkillService skills) {
        this.developers = developers;
        this.skills = skills;
    }

    private Developer findDeveloper(Long id) {
        return developers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private DeveloperResponseDTO toDTO(Developer d) {
        List<String> names = d.getSkills().stream().map(Skill::getName).sorted().toList();
        return new DeveloperResponseDTO(d.getDeveloperId(), d.getName(), d.getEmail(),
                d.getBio(), d.getYearsOfExperience(), d.getGitHubURL(), d.getLinkedInURL(),
                names, d.getActiveProjectCount(), d.getCreatedAt(), d.getUpdatedAt());
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developers.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long id) {
        return toDTO(findDeveloper(id));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developers.getDeveloperBySkill(skill.trim()).stream().map(this::toDTO).toList();
    }

    private void checkContact(Long id, String email, String phone) {
        // On update the same developer can keep their own email and phone.
        if (email != null && developers.findByEmailIgnoreCase(email)
                .filter(d -> !d.getDeveloperId().equals(id)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }
        if (phone != null && developers.findByPhoneNumber(phone)
                .filter(d -> !d.getDeveloperId().equals(id)).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone already in use");
        }
    }

    private DeveloperResponseDTO saveDetails(Developer d, CreateDeveloperRequestDTO request) {
        checkContact(d.getDeveloperId(), request.email(), request.phoneNumber());
        d.setName(request.name());
        d.setEmail(request.email());
        d.setPhoneNumber(request.phoneNumber());
        d.setBio(request.bio());
        d.setGitHubURL(request.githubUrl());
        d.setLinkedInURL(request.linkedInUrl());
        d.setYearsOfExperience(request.yearsOfExperience());
        d.getSkills().clear();
        d.addSkills(skills.findSkills(request.skillIds()));
        return toDTO(developers.saveAndFlush(d));
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        return saveDetails(new Developer(), request);
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long id, CreateDeveloperRequestDTO request) {
        return saveDetails(findDeveloper(id), request);
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request) {
        Developer d = findDeveloper(id);
        checkContact(id, request.email(), request.phoneNumber());
        if (request.name() != null) d.setName(request.name());
        if (request.email() != null) d.setEmail(request.email());
        if (request.phoneNumber() != null) d.setPhoneNumber(request.phoneNumber());
        if (request.bio() != null) d.setBio(request.bio());
        if (request.githubUrl() != null) d.setGitHubURL(request.githubUrl());
        if (request.linkedInUrl() != null) d.setLinkedInURL(request.linkedInUrl());
        if (request.yearsOfExperience() != null) d.setYearsOfExperience(request.yearsOfExperience());
        if (request.skillIds() != null) {
            d.getSkills().clear();
            d.addSkills(skills.findSkills(request.skillIds()));
        }
        return toDTO(developers.saveAndFlush(d));
    }
}
