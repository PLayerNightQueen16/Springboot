package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;

public class AddProjectMemberRequest {

    @NotNull(message = "Developer ID is required")
    private Long developerId;

    private ProjectMemberRole role = ProjectMemberRole.MEMBER;

    public AddProjectMemberRequest() {
    }

    public AddProjectMemberRequest(Long developerId, ProjectMemberRole role) {
        this.developerId = developerId;
        this.role = role;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }
}
