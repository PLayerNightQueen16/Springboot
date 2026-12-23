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
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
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
    public PageResponseDTO<DeveloperResponse> getAllDevelopers(int page, int size, String sort, String order) {
        Pageable pageable = buildPageable(page, size, sort, order);
        Page<Developer> developerIdsPage = developerRepository.findAll(pageable);

        List<Long> ids = developerIdsPage.getContent().stream()
                .map(Developer::getId)
                .toList();

        List<DeveloperResponse> content;
        if (ids.isEmpty()) {
            content = List.of();
        } else {
            Map<Long, Developer> byId = developerRepository.getDeveloperWithSkill(ids).stream()
                    .collect(Collectors.toMap(Developer::getId, Function.identity()));
            content = ids.stream()
                    .map(byId::get)
                    .filter(Objects::nonNull)
                    .map(DeveloperResponse::fromEntity)
                    .toList();
        }

        return new PageResponseDTO<>(
                content,
                developerIdsPage.getNumber(),
                developerIdsPage.getSize(),
                developerIdsPage.getTotalElements(),
                developerIdsPage.isFirst(),
                developerIdsPage.isLast()
        );
    }

    @Override
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
        return DeveloperResponse.fromEntity(developer);
    }

    @Override
    public PageResponseDTO<DeveloperResponse> getDeveloperBySkill(
            String skill, int page, int size, String sort, String order) {
        Pageable pageable = buildPageable(page, size, sort, order);
        Page<DeveloperResponse> developerPage = developerRepository.getDeveloperBySkill(skill, pageable)
                .map(DeveloperResponse::fromEntity);

        return PageResponseDTO.of(developerPage);
    }

    @Override
    @Transactional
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
    @Transactional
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
    @Transactional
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

    private Pageable buildPageable(int page, int size, String sort, String order) {
        int clampedSize = size > MAX_PAGE_SIZE ? MAX_PAGE_SIZE : (size < 1 ? DEFAULT_PAGE_SIZE : size);
        int safePage = Math.max(page, 0);
        String sortField = (sort == null || sort.isBlank()) ? DEFAULT_SORT_FIELD : sort.trim();
        Sort.Direction direction = "desc".equalsIgnoreCase(order) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(safePage, clampedSize, Sort.by(direction, sortField));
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
