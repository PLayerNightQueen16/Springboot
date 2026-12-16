package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.SkillDto;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProjectResponse {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private DeveloperSummaryResponse projectOwner;
    private ProjectStatus status;
    private String gitHubUrl;
    private List<String> skills = new ArrayList<>();
    private List<SkillDto> techStack = new ArrayList<>();
    private List<ProjectMemberResponse> members = new ArrayList<>();
    private LocalDateTime projectCreatedAt;

    public ProjectResponse() {
    }

    public static ProjectResponse fromEntity(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        if (project.getProjectOwner() != null) {
            response.setProjectOwner(DeveloperSummaryResponse.fromEntity(project.getProjectOwner()));
        }
        response.setStatus(project.getStatus());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setSkills(project.getSkills() != null ? new ArrayList<>(project.getSkills()) : new ArrayList<>());
        response.setTechStack(project.getTechStack() != null
                ? project.getTechStack().stream().map(SkillDto::fromEntity).toList()
                : new ArrayList<>());
        response.setMembers(project.getMembers() != null
                ? project.getMembers().stream().map(ProjectMemberResponse::fromEntity).toList()
                : new ArrayList<>());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        return response;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public DeveloperSummaryResponse getProjectOwner() {
        return projectOwner;
    }

    public void setProjectOwner(DeveloperSummaryResponse projectOwner) {
        this.projectOwner = projectOwner;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills != null ? new ArrayList<>(skills) : new ArrayList<>();
    }

    public List<SkillDto> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<SkillDto> techStack) {
        this.techStack = techStack != null ? new ArrayList<>(techStack) : new ArrayList<>();
    }

    public List<ProjectMemberResponse> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberResponse> members) {
        this.members = members != null ? new ArrayList<>(members) : new ArrayList<>();
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) {
        this.projectCreatedAt = projectCreatedAt;
    }
}
