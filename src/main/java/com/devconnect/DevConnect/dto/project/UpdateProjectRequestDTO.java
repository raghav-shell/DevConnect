package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Full replacement (PUT) request DTO for Project.
 * All client-editable fields are replaced; server-managed fields (projectId, createdAt) are excluded.
 */
public class UpdateProjectRequestDTO {

    private String projectTitle;
    private String description;
    private Long ownerId;
    private String githubUrl;
    private List<String> techStack;

    public UpdateProjectRequestDTO() {}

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
