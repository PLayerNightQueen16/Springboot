package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public Page<DeveloperResponseDTO> getAllDevelopers() {
        Pageable paegable = PageRequest.of(0, 20);
         Page<Developer> developerPage = developerRepository.findAll(paegable);
    }

    @Override
    public Optional<DeveloperResponseDTO> getDeveloperById(Long id) {
        Optional<Developer> developer = developerRepository.findById(id);

        // Create DeveloperResponseDTO from Developer Entity.
        DeveloperResponseDTO developerResponseDTO = new DeveloperResponseDTO();

        return Optional.of(developerResponseDTO);
    }

    @Override
    public List<Developer> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill);
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequest request) {

        if(developerRepository.findByEmailORPhoneNumber(
                request.getEmail(), request.getPhoneNumber()).isPresent()) {
            return null;
        }

        Developer developer = new Developer();
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        // Set the remaining values

        developerRepository.save(developer);

        return new DeveloperResponseDTO();
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(
            Long id, UpdateDeveloperRequestDTO request) {

        boolean isPresent = developerRepository.existsById(id);
        if(!isPresent) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }

        Developer developer = new Developer();
        developer.setId(id);
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setYearsOfExperience(request.getYearsOfExperience());
//        developer.addSkills(request.getSkills());

        Developer updatedDeveloper = developerRepository.save(developer);

        return new DeveloperResponseDTO();
    }

    @Override
    public Developer updateDeveloper(Long id, Map<String, Object> updates) {
        if(!developerStore.containsKey(id)) {
            return new Developer();
        }


    }

    public Developer updateDeveloperName(Long id, String name) {

    }

    public Developer updateDeveloperEmail(Long id, String email) {

    }

}
