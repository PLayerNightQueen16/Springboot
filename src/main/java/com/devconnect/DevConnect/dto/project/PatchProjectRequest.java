package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.SkillDto;
import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Partial-update request contract for PATCH /api/v1/projects/{projectId}.
 * Null or omitted fields leave existing values unchanged.
 */
public class PatchProjectRequest {

    @Size(max = 255, message = "Project title must not exceed 255 characters")
    private String projectTitle;

    private String projectDescription;

    private Long projectOwnerId;

    private ProjectStatus status;

    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    private String gitHubUrl;

    private List<String> skills;

    private List<SkillDto> techStack;

    private List<Long> memberIds;

    public PatchProjectRequest() {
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

    public Long getProjectOwnerId() {
        return projectOwnerId;
    }

    public void setProjectOwnerId(Long projectOwnerId) {
        this.projectOwnerId = projectOwnerId;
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
        this.skills = skills;
    }

    public List<SkillDto> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<SkillDto> techStack) {
        this.techStack = techStack;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }
}
