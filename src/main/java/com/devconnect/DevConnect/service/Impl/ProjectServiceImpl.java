package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponseDTO> getProjectById(Long id) {
        return projectRepository.findById(id)
                .map(ProjectResponseDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findBySkillName(skill)
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO) {
        validateRequiredProjectFields(
                createProjectRequestDTO.getProjectTitle(),
                createProjectRequestDTO.getDescription(),
                createProjectRequestDTO.getOwnerId());

        Developer owner = developerRepository.findById(createProjectRequestDTO.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found"));

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwner_DeveloperId(
                createProjectRequestDTO.getProjectTitle(), owner.getDeveloperId())) {
            return null;
        }

        Project project = new Project();
        project.setProjectTitle(createProjectRequestDTO.getProjectTitle());
        project.setDescription(createProjectRequestDTO.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(createProjectRequestDTO.getGithubUrl());
        project.setTechStack(skillResolver.resolveSkills(createProjectRequestDTO.getTechStack()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public Optional<ProjectResponseDTO> replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO) {
        Optional<Project> existingOpt = projectRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        validateRequiredProjectFields(
                updateProjectRequestDTO.getProjectTitle(),
                updateProjectRequestDTO.getDescription(),
                updateProjectRequestDTO.getOwnerId());

        Developer owner = developerRepository.findById(updateProjectRequestDTO.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found"));

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwner_DeveloperIdAndProjectIdNot(
                updateProjectRequestDTO.getProjectTitle(), owner.getDeveloperId(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Owner already has a project with this title");
        }

        Project existing = existingOpt.get();
        existing.setProjectTitle(updateProjectRequestDTO.getProjectTitle());
        existing.setDescription(updateProjectRequestDTO.getDescription());
        existing.setOwner(owner);
        existing.setGithubUrl(updateProjectRequestDTO.getGithubUrl());
        existing.setTechStack(skillResolver.resolveSkills(updateProjectRequestDTO.getTechStack()));

        Project saved = projectRepository.save(existing);
        return Optional.of(ProjectResponseDTO.from(saved));
    }

    @Override
    @Transactional
    public Optional<ProjectResponseDTO> updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO) {
        Optional<Project> existingOpt = projectRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        Project existing = existingOpt.get();

        if (patchProjectRequestDTO.getProjectTitle() != null) {
            requireNonBlank(patchProjectRequestDTO.getProjectTitle(), "projectTitle");
        }
        if (patchProjectRequestDTO.getDescription() != null) {
            requireNonBlank(patchProjectRequestDTO.getDescription(), "description");
        }

        Developer targetOwner = existing.getOwner();
        if (patchProjectRequestDTO.getOwnerId() != null) {
            targetOwner = developerRepository.findById(patchProjectRequestDTO.getOwnerId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Owner developer not found"));
        }

        String targetTitle = patchProjectRequestDTO.getProjectTitle() != null
                ? patchProjectRequestDTO.getProjectTitle()
                : existing.getProjectTitle();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwner_DeveloperIdAndProjectIdNot(
                targetTitle, targetOwner.getDeveloperId(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Owner already has a project with this title");
        }

        if (patchProjectRequestDTO.getProjectTitle() != null) {
            existing.setProjectTitle(patchProjectRequestDTO.getProjectTitle());
        }
        if (patchProjectRequestDTO.getDescription() != null) {
            existing.setDescription(patchProjectRequestDTO.getDescription());
        }
        if (patchProjectRequestDTO.getOwnerId() != null) {
            existing.setOwner(targetOwner);
        }
        if (patchProjectRequestDTO.getGithubUrl() != null) {
            existing.setGithubUrl(patchProjectRequestDTO.getGithubUrl());
        }
        if (patchProjectRequestDTO.getTechStack() != null) {
            existing.setTechStack(skillResolver.resolveSkills(patchProjectRequestDTO.getTechStack()));
        }

        Project saved = projectRepository.save(existing);
        return Optional.of(ProjectResponseDTO.from(saved));
    }

    private void validateRequiredProjectFields(String projectTitle, String description, Long ownerId) {
        requireNonBlank(projectTitle, "projectTitle");
        requireNonBlank(description, "description");
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }
    }
}
