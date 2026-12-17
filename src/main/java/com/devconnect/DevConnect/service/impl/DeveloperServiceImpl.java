package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFALUT_PAGE_SIZE = 20;
    private static final String DEFAULT_SORT_FIELD = "name";


    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(
            int page,int  size,String sort,String order
    ) {

        if(size > MAX_PAGE_SIZE) {
            size = MAX_PAGE_SIZE;
        }

        if(size < 1) {
            size = DEFALUT_PAGE_SIZE;
        }

        if(page < 0) {
            page = 0;
        }

        Sort sorted;

        if(order.equals("asc")) {
            sorted = Sort.by(Sort.Direction.ASC,sort);
        } else {
            sorted = Sort.by(Sort.Direction.DESC,sort);
        }

        Pageable paegable = PageRequest.of(page, size, sorted);
         Page<Developer> developerPage = developerRepository.findAll(paegable);

         Page<DeveloperResponseDTO> developerResponsePage = developerPage.
                 map(DeveloperResponseDTO::from);

         return PageResponseDTO.of(developerResponsePage);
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
