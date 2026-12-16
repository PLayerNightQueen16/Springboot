package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

public class DeveloperSummaryResponse {

    private Long id;
    private String name;
    private String email;

    public DeveloperSummaryResponse() {
    }

    public DeveloperSummaryResponse(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public static DeveloperSummaryResponse fromEntity(Developer developer) {
        return new DeveloperSummaryResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
