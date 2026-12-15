package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class SkillService implements CommandLineRunner {
    private final SkillRepository skills;

    public SkillService(SkillRepository skills) {
        this.skills = skills;
    }

    // Give a fresh database a few skills to use in requests.
    @Override
    public void run(String... args) {
        if (skills.count() == 0) {
            skills.saveAll(List.of(new Skill("Java", "Language"),
                    new Skill("Python", "Language"), new Skill("Spring Boot", "Framework"),
                    new Skill("React", "Library"), new Skill("SQL", "Language")));
        }
    }

    public List<Skill> findSkills(List<Long> ids) {
        List<Skill> result = new ArrayList<>();
        if (ids != null) {
            for (Long id : new LinkedHashSet<>(ids)) {
                result.add(skills.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", id)));
            }
        }
        return result;
    }
}
