package com.combos.TaskManager.repository;

import com.combos.TaskManager.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByMembers_User_Id(Long membersUserId);
}
