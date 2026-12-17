package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;

import java.util.List;

public interface DeveloperService {

    PageResponseDTO<DeveloperResponse> getAllDevelopers(int page, int size, String sort, String order);

    DeveloperResponse getDeveloperById(Long id);

    List<DeveloperResponse> getDeveloperBySkill(String skill);

    DeveloperResponse createDeveloper(CreateDeveloperRequest createDeveloperRequest);

    DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest replaceDeveloperRequest);

    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest patchDeveloperRequest);
}
