package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;

public interface DeveloperService {

    PageResponseDTO<DeveloperResponse> getAllDevelopers(int page, int size, String sort, String order);

    DeveloperResponse getDeveloperById(Long id);

    PageResponseDTO<DeveloperResponse> getDeveloperBySkill(
            String skill, int page, int size, String sort, String order);

    DeveloperResponse createDeveloper(CreateDeveloperRequest createDeveloperRequest);

    DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest replaceDeveloperRequest);

    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest patchDeveloperRequest);
}
