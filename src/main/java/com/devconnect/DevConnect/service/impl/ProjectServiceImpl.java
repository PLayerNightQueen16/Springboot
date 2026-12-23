package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.AddProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final SkillHelper skillHelper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMemberRepository projectMemberRepository,
                              SkillHelper skillHelper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.skillHelper = skillHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return ProjectResponse.fromEntity(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return projectRepository.findBySkill(skill).stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {
        Developer owner = findDeveloperOrThrow(request.getProjectOwnerId());

        if (projectRepository.existsByProjectTitleAndProjectOwnerId(
                request.getProjectTitle(), owner.getId())) {
            throw new DuplicateResourceException(
                    "Project '" + request.getProjectTitle() + "' already exists for owner id " + owner.getId());
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setProjectOwner(owner);
        project.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.PLANNING);
        project.setGitHubUrl(request.getGitHubUrl());
        project.setSkills(request.getSkills());
        project.setTechStack(skillHelper.resolveSkillDtos(request.getTechStack()));

        Project saved = projectRepository.save(project);
        syncProjectMembers(saved, request.getMemberIds());
        saved = projectRepository.saveAndFlush(saved);

        return ProjectResponse.fromEntity(saved);
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        Project existing = findProjectOrThrow(projectId);
        Developer owner = findDeveloperOrThrow(request.getProjectOwnerId());

        if (projectRepository.existsByProjectTitleAndProjectOwnerIdAndProjectIdNot(
                request.getProjectTitle(), owner.getId(), projectId)) {
            throw new DuplicateResourceException(
                    "Project '" + request.getProjectTitle() + "' already exists for owner id " + owner.getId());
        }

        existing.setProjectTitle(request.getProjectTitle());
        existing.setProjectDescription(request.getProjectDescription());
        existing.setProjectOwner(owner);
        existing.setStatus(request.getStatus());
        existing.setGitHubUrl(request.getGitHubUrl());
        existing.setSkills(request.getSkills());
        existing.setTechStack(skillHelper.resolveSkillDtos(request.getTechStack()));

        syncProjectMembers(existing, request.getMemberIds());
        Project saved = projectRepository.saveAndFlush(existing);

        return ProjectResponse.fromEntity(saved);
    }

    @Override
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project existing = findProjectOrThrow(projectId);

        String targetTitle = request.getProjectTitle() != null
                ? request.getProjectTitle()
                : existing.getProjectTitle();
        Developer targetOwner = request.getProjectOwnerId() != null
                ? findDeveloperOrThrow(request.getProjectOwnerId())
                : existing.getProjectOwner();

        if (projectRepository.existsByProjectTitleAndProjectOwnerIdAndProjectIdNot(
                targetTitle, targetOwner.getId(), projectId)) {
            throw new DuplicateResourceException(
                    "Project '" + targetTitle + "' already exists for owner id " + targetOwner.getId());
        }

        if (request.getProjectTitle() != null) {
            existing.setProjectTitle(request.getProjectTitle());
        }
        if (request.getProjectDescription() != null) {
            existing.setProjectDescription(request.getProjectDescription());
        }
        if (request.getProjectOwnerId() != null) {
            existing.setProjectOwner(targetOwner);
        }
        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }
        if (request.getGitHubUrl() != null) {
            existing.setGitHubUrl(request.getGitHubUrl());
        }
        if (request.getSkills() != null) {
            existing.setSkills(request.getSkills());
        }
        if (request.getTechStack() != null) {
            existing.setTechStack(skillHelper.resolveSkillDtos(request.getTechStack()));
        }
        if (request.getMemberIds() != null) {
            syncProjectMembers(existing, request.getMemberIds());
        }

        Project saved = projectRepository.saveAndFlush(existing);
        return ProjectResponse.fromEntity(saved);
    }

    @Override
    public ProjectMemberResponse addProjectMember(Long projectId, AddProjectMemberRequest request) {
        Project project = findProjectOrThrow(projectId);
        Developer developer = findDeveloperOrThrow(request.getDeveloperId());

        if (projectMemberRepository.existsByProjectProjectIdAndDeveloperId(projectId, developer.getId())) {
            throw new DuplicateResourceException(
                    "Developer " + developer.getId() + " is already a member of project " + projectId);
        }

        ProjectMemberRole role = request.getRole() != null ? request.getRole() : ProjectMemberRole.MEMBER;
        ProjectMember saved = projectMemberRepository.save(new ProjectMember(project, developer, role));
        project.getMembers().add(saved);

        return ProjectMemberResponse.fromEntity(saved);
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "projectId", projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void syncProjectMembers(Project project, List<Long> memberIds) {
        Set<Long> targetIds = memberIds == null
                ? Set.of()
                : memberIds.stream()
                        .filter(Objects::nonNull)
                        .collect(Collectors.toCollection(LinkedHashSet::new));

        project.getMembers().removeIf(member -> !targetIds.contains(member.getDeveloper().getId()));

        Set<Long> existingMemberIds = project.getMembers().stream()
                .map(member -> member.getDeveloper().getId())
                .collect(Collectors.toSet());

        for (Long developerId : targetIds) {
            if (!existingMemberIds.contains(developerId)) {
                Developer memberDev = findDeveloperOrThrow(developerId);
                project.getMembers().add(new ProjectMember(project, memberDev, ProjectMemberRole.MEMBER));
            }
        }
    }
}
