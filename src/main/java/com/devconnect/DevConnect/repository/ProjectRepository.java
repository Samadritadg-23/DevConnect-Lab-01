package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("select distinct p from Project p join p.techStack s where lower(s.name) = lower(:skill)")
    List<Project> getProjectsBySkill(@Param("skill") String skill);

    @Query("""
            select distinct p from Project p left join p.members m
            where p.owner.developerId = :id or m.developer.developerId = :id
            """)
    List<Project> getProjectsByDeveloperId(@Param("id") Long id);
}
