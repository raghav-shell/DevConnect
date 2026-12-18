package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId)
                .map(DeveloperResponseDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill)
                .stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO) {
        if (developerRepository.existsByEmailOrPhoneNumber(
                createDeveloperRequestDTO.getEmail(), createDeveloperRequestDTO.getPhoneNumber())) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(createDeveloperRequestDTO.getName());
        newDeveloper.setEmail(createDeveloperRequestDTO.getEmail());
        newDeveloper.setPhoneNumber(createDeveloperRequestDTO.getPhoneNumber());
        newDeveloper.setBio(createDeveloperRequestDTO.getBio());
        newDeveloper.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());
        newDeveloper.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        newDeveloper.setYearsOfExperience(createDeveloperRequestDTO.getYearsOfExperience());
        newDeveloper.setSkills(skillResolver.resolveSkills(createDeveloperRequestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public Optional<DeveloperResponseDTO> replaceDeveloper(
            Long developerId, UpdateDeveloperRequestDTO updateDeveloperRequestDTO) {
        Optional<Developer> existingOpt = developerRepository.findById(developerId);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        validateRequiredDeveloperFields(updateDeveloperRequestDTO);

        checkUniqueConstraintsForUpdate(
                developerId,
                updateDeveloperRequestDTO.getEmail(),
                updateDeveloperRequestDTO.getPhoneNumber());

        Developer existing = existingOpt.get();
        existing.setName(updateDeveloperRequestDTO.getName());
        existing.setEmail(updateDeveloperRequestDTO.getEmail());
        existing.setPhoneNumber(updateDeveloperRequestDTO.getPhoneNumber());
        existing.setBio(updateDeveloperRequestDTO.getBio());
        existing.setGitHubURL(updateDeveloperRequestDTO.getGithubUrl());
        existing.setLinkedInURL(updateDeveloperRequestDTO.getLinkedInUrl());
        existing.setYearsOfExperience(updateDeveloperRequestDTO.getYearsOfExperience());
        existing.setSkills(skillResolver.resolveSkills(updateDeveloperRequestDTO.getSkills()));

        Developer saved = developerRepository.save(existing);
        return Optional.of(DeveloperResponseDTO.from(saved));
    }

    @Override
    @Transactional
    public Optional<DeveloperResponseDTO> updateDeveloper(
            Long developerId, PatchDeveloperRequestDTO patchDeveloperRequestDTO) {
        Optional<Developer> existingOpt = developerRepository.findById(developerId);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        Developer existing = existingOpt.get();

        String newEmail = patchDeveloperRequestDTO.getEmail();
        String newPhone = patchDeveloperRequestDTO.getPhoneNumber();
        if (patchDeveloperRequestDTO.getName() != null) {
            requireNonBlank(patchDeveloperRequestDTO.getName(), "name");
        }
        if (newEmail != null) {
            requireNonBlank(newEmail, "email");
        }
        if (newPhone != null) {
            requireNonBlank(newPhone, "phoneNumber");
        }
        if (patchDeveloperRequestDTO.getBio() != null) {
            requireNonBlank(patchDeveloperRequestDTO.getBio(), "bio");
        }
        checkUniqueConstraintsForUpdate(developerId, newEmail, newPhone);

        if (patchDeveloperRequestDTO.getName() != null) {
            existing.setName(patchDeveloperRequestDTO.getName());
        }
        if (newEmail != null) {
            existing.setEmail(newEmail);
        }
        if (newPhone != null) {
            existing.setPhoneNumber(newPhone);
        }
        if (patchDeveloperRequestDTO.getBio() != null) {
            existing.setBio(patchDeveloperRequestDTO.getBio());
        }
        if (patchDeveloperRequestDTO.getGithubUrl() != null) {
            existing.setGitHubURL(patchDeveloperRequestDTO.getGithubUrl());
        }
        if (patchDeveloperRequestDTO.getLinkedInUrl() != null) {
            existing.setLinkedInURL(patchDeveloperRequestDTO.getLinkedInUrl());
        }
        if (patchDeveloperRequestDTO.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(patchDeveloperRequestDTO.getYearsOfExperience());
        }
        if (patchDeveloperRequestDTO.getSkills() != null) {
            existing.setSkills(skillResolver.resolveSkills(patchDeveloperRequestDTO.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return Optional.of(DeveloperResponseDTO.from(saved));
    }

    private void validateRequiredDeveloperFields(UpdateDeveloperRequestDTO dto) {
        requireNonBlank(dto.getName(), "name");
        requireNonBlank(dto.getEmail(), "email");
        requireNonBlank(dto.getPhoneNumber(), "phoneNumber");
        requireNonBlank(dto.getBio(), "bio");
        if (dto.getYearsOfExperience() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "yearsOfExperience is required");
        }
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }
    }

    private void checkUniqueConstraintsForUpdate(Long developerId, String email, String phoneNumber) {
        if (email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use by another developer");
        }
        if (phoneNumber != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already in use by another developer");
        }
    }
}
