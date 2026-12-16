package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;

public class ProjectMemberResponse {

    private Long id;
    private Long developerId;
    private String developerName;
    private ProjectMemberRole role;
    private LocalDateTime joinedAt;

    public ProjectMemberResponse() {
    }

    public ProjectMemberResponse(Long id, Long developerId, String developerName, ProjectMemberRole role, LocalDateTime joinedAt) {
        this.id = id;
        this.developerId = developerId;
        this.developerName = developerName;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public static ProjectMemberResponse fromEntity(ProjectMember member) {
        return new ProjectMemberResponse(
                member.getId(),
                member.getDeveloper().getId(),
                member.getDeveloper().getName(),
                member.getRole(),
                member.getJoinedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public void setDeveloperName(String developerName) {
        this.developerName = developerName;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
