package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DeveloperService {

    /*
    Retrieves all the developer profiles
     */
    PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(int page,int  size,String sort,String order);

    /*
    Retrieves a developer profile by ID
     */
    Optional<DeveloperResponseDTO> getDeveloperById(Long id);

    /*
    Search developers by skill(Case-Sensitive)
     */
    PageResponseDTO<DeveloperResponseDTO> getDeveloperBySkill(String skill,int page,
                                                              int size,
                                                              String sort,
                                                              String order);

    /*
    Create a new Developer Profile
     */
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequest createDeveloperRequest);

    /*
    Update the complete Developer Profile
     */
    public DeveloperResponseDTO replaceDeveloper(Long id
            , UpdateDeveloperRequestDTO request);

    /*
    Partially update a developer profile
     */
    Developer updateDeveloper(Long id, Map<String, Object> updates);



}
