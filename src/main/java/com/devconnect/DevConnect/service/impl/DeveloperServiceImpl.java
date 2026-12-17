package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final String DEFAULT_SORT_FIELD = "name";

    private final DeveloperRepository developerRepository;
    private final SkillHelper skillHelper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillHelper skillHelper) {
        this.developerRepository = developerRepository;
        this.skillHelper = skillHelper;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<DeveloperResponse> getAllDevelopers(int page, int size, String sort, String order) {
        int clampedSize = size > MAX_PAGE_SIZE ? MAX_PAGE_SIZE : (size < 1 ? DEFAULT_PAGE_SIZE : size);
        int safePage = Math.max(page, 0);
        String sortField = (sort == null || sort.isBlank()) ? DEFAULT_SORT_FIELD : sort.trim();
        Sort.Direction direction = "desc".equalsIgnoreCase(order) ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(safePage, clampedSize, Sort.by(direction, sortField));
        Page<DeveloperResponse> developerPage = developerRepository.findAll(pageable)
                .map(DeveloperResponse::fromEntity);

        return PageResponseDTO.of(developerPage);
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
        return DeveloperResponse.fromEntity(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponse::fromEntity)
                .toList();
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (developerRepository.findByEmailOrPhoneNumber(
                request.getEmail(), request.getPhoneNumber()).isPresent()) {
            throw new DuplicateResourceException("Developer with the same email or phone number already exists");
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skillHelper.resolveSkillDtos(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return DeveloperResponse.fromEntity(saved);
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));

        validateNoConflictForUpdate(id, request.getEmail(), request.getPhoneNumber());

        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        existing.setPhoneNumber(request.getPhoneNumber());
        existing.setBio(request.getBio());
        existing.setCity(request.getCity());
        existing.setGithubInURL(request.getGithubUrl());
        existing.setLinkedInURL(request.getLinkedInUrl());
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(skillHelper.resolveSkillDtos(request.getSkills()));

        Developer saved = developerRepository.save(existing);
        return DeveloperResponse.fromEntity(saved);
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));

        validateNoConflictForUpdate(id, request.getEmail(), request.getPhoneNumber());

        if (request.getName() != null) {
            existing.setName(request.getName());
        }
        if (request.getEmail() != null) {
            existing.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            existing.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            existing.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            existing.setCity(request.getCity());
        }
        if (request.getGithubUrl() != null) {
            existing.setGithubInURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            existing.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkills() != null) {
            existing.setSkills(skillHelper.resolveSkillDtos(request.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return DeveloperResponse.fromEntity(saved);
    }

    private void validateNoConflictForUpdate(Long id, String email, String phoneNumber) {
        if (email != null && developerRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException("Developer with email '" + email + "' already exists");
        }
        if (phoneNumber != null && developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
            throw new DuplicateResourceException("Developer with phoneNumber '" + phoneNumber + "' already exists");
        }
    }
}
