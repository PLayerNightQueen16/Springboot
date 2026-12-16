package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.SkillDto;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class SkillHelper {

    private final SkillRepository skillRepository;

    public SkillHelper(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * Resolves SkillDto inputs to managed Skill entities, creating missing skills
     * by case-insensitive name to prevent unique-constraint conflicts.
     */
    public List<Skill> resolveSkillDtos(List<SkillDto> incomingSkills) {
        if (incomingSkills == null || incomingSkills.isEmpty()) {
            return new ArrayList<>();
        }
        List<Skill> resolved = new ArrayList<>();
        for (SkillDto incoming : incomingSkills) {
            if (incoming == null) {
                continue;
            }
            Skill managed = resolveSingleSkill(incoming);
            if (managed != null && !resolved.contains(managed)) {
                resolved.add(managed);
            }
        }
        return resolved;
    }

    private Skill resolveSingleSkill(SkillDto incoming) {
        if (incoming.getId() != null) {
            Optional<Skill> byId = skillRepository.findById(incoming.getId());
            if (byId.isPresent()) {
                return byId.get();
            }
        }
        if (incoming.getName() == null || incoming.getName().isBlank()) {
            return null;
        }
        String normalizedName = incoming.getName().trim();
        return skillRepository.findByNameIgnoreCase(normalizedName)
                .orElseGet(() -> skillRepository.save(new Skill(normalizedName, incoming.getCategory())));
    }
}
