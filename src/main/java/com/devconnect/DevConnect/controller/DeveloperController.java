package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }


    @GetMapping
    public ResponseEntity<PageResponseDTO<DeveloperResponseDTO>> getAllDevelopers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String order
    ) {
        PageResponseDTO<DeveloperResponseDTO> responseDTO =
                developerService.getAllDevelopers(page, size, sort, order);

        return ResponseEntity.ok(responseDTO);
    }

    // Path Variable
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperByID(@PathVariable Long id) {
        Optional<DeveloperResponseDTO> developer = developerService.getDeveloperById(id);

        if(developer.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developer.get());

    }

    @GetMapping("/search")
    public ResponseEntity<PageResponseDTO<DeveloperResponseDTO>> getDevelopersBySkill(
            @RequestParam String skill,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String order
    ) {

        PageResponseDTO<DeveloperResponseDTO> response =
                developerService.getDeveloperBySkill(skill, page, size, sort, order);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequest createDeveloperRequest) {

        DeveloperResponseDTO responseDTO = developerService.createDeveloper(createDeveloperRequest);
        if(responseDTO == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }


        return ResponseEntity.status(HttpStatus.CREATED).
                body(responseDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(@PathVariable Long id
            ,@Valid @RequestBody UpdateDeveloperRequestDTO requestDTO) {

        return ResponseEntity.ok(developerService.replaceDeveloper(id, requestDTO));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Developer> updateDeveloper(@PathVariable Long id,
                                                     @RequestBody Map<String, Object> updates) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, updates));
    }

}
