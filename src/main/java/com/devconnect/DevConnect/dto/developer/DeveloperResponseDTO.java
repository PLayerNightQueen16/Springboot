package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;
import java.util.stream.Collectors;

public class DeveloperResponseDTO {

    private Long developerId;
    private String developerName;
    private String developerEmail;
    private String developerPhoneNumber;
    private String bio;
    private List<String> skills;
    private String githubUrl;
    private String linkedInUrl;
    private Double yearsOfExperience;

    public DeveloperResponseDTO() {

    }

    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setDeveloperId(developer.getId());
        dto.setDeveloperName(developer.getName());
        dto.setDeveloperEmail(developer.getEmail());
        dto.setDeveloperPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        // Map the Set<Skill> to a List<String> of skill names
        // The null check guards against lazy-loading scenarios where skills
        // might not have been fetched from the database yet.
        if (developer.getSkills() != null) {
            dto.skills = developer.getSkills()
                    .stream()
                    .map(Skill::getName)
                    .sorted()
                    .collect(Collectors.toList());
        } else {
            dto.skills = List.of();
        }

        return dto;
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

    public String getDeveloperEmail() {
        return developerEmail;
    }

    public void setDeveloperEmail(String developerEmail) {
        this.developerEmail = developerEmail;
    }

    public String getDeveloperPhoneNumber() {
        return developerPhoneNumber;
    }

    public void setDeveloperPhoneNumber(String developerPhoneNumber) {
        this.developerPhoneNumber = developerPhoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }
}
