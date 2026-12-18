package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Partial update (PATCH) request DTO for Project.
 * Omitted or explicit null fields leave existing values unchanged; non-null fields overwrite them.
 */
public class PatchProjectRequestDTO {

    private String projectTitle;
    private String description;
    private Long ownerId;
    private String githubUrl;
    private List<String> techStack;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }
}
