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
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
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
         Page<Developer> developerIdsPage = developerRepository.findAll(paegable);

         List<Long> ids = developerIdsPage.getContent().stream().map(Developer::getId).toList();

         List<Developer> developerWithSkills = developerRepository.getDeveloperWithSkill(ids);

         List<DeveloperResponseDTO> developerResponse = developerWithSkills.stream().
                 map(DeveloperResponseDTO::from).toList();

         PageResponseDTO<DeveloperResponseDTO> response = new PageResponseDTO<>();
         response.setContent(developerResponse);
         response.setTotalElements(developerIdsPage.getTotalElements());
         response.setPage(developerIdsPage.getNumber());
         response.setSize(developerIdsPage.getSize());
         response.setFirst(developerIdsPage.isFirst());
         response.setLast(developerIdsPage.isLast());

         return response;
    }

    @Override
    public Optional<DeveloperResponseDTO> getDeveloperById(Long id) {
        Optional<Developer> developer = developerRepository.findById(id);

        // Create DeveloperResponseDTO from Developer Entity.
        DeveloperResponseDTO developerResponseDTO = new DeveloperResponseDTO();

        return Optional.of(developerResponseDTO);
    }

    @Override
    public PageResponseDTO<DeveloperResponseDTO> getDeveloperBySkill(
            String skill,
            int page,
            int size,
            String sort,
            String order) {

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

        Page<Developer> devleoperPage = developerRepository.getDeveloperBySkill(skill, paegable);
        Page<DeveloperResponseDTO> developerResponseage =
                devleoperPage.map(DeveloperResponseDTO::from);

        return PageResponseDTO.of(developerResponseage);
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequest request) {

        if(developerRepository.findByEmailOrPhoneNumber(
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
//        if(!developerStore.containsKey(id)) {
//            return new Developer();
//        }

        return null;

    }

    public Developer updateDeveloperName(Long id, String name) {
        return null;
    }

    public Developer updateDeveloperEmail(Long id, String email) {
        return null;
    }

}
