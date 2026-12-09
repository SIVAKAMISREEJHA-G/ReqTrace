package com.reqtrace.service;

import com.reqtrace.dto.ProjectDTO;
import com.reqtrace.exception.BadRequestException;
import com.reqtrace.exception.ResourceNotFoundException;
import com.reqtrace.model.Project;
import com.reqtrace.model.User;
import com.reqtrace.repository.ProjectRepository;
import com.reqtrace.repository.RequirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final RequirementRepository requirementRepository;
    private final AuthService authService;
    private final AuditService auditService;

    public ProjectService(ProjectRepository projectRepository,
                          RequirementRepository requirementRepository,
                          AuthService authService,
                          AuditService auditService) {
        this.projectRepository = projectRepository;
        this.requirementRepository = requirementRepository;
        this.authService = authService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ProjectDTO> findAll() {
        return projectRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectDTO findById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        return toDto(project);
    }

    @Transactional
    public ProjectDTO create(ProjectDTO dto) {
        String key = dto.getProjectKey().trim().toUpperCase();
        if (projectRepository.existsByProjectKeyIgnoreCase(key)) {
            throw new BadRequestException("Project key '" + key + "' already exists");
        }
        User currentUser = authService.getCurrentUserEntity();
        Project project = new Project();
        project.setProjectKey(key);
        project.setName(dto.getName().trim());
        project.setDescription(dto.getDescription());
        project.setCreatedBy(currentUser);

        Project saved = projectRepository.save(project);
        auditService.log("PROJECT", saved.getId(), saved.getProjectKey(), "CREATED",
                "Created project " + saved.getProjectKey() + " (" + saved.getName() + ")");
        return toDto(saved);
    }

    @Transactional
    public ProjectDTO update(Long id, ProjectDTO dto) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        String newKey = dto.getProjectKey().trim().toUpperCase();
        if (!project.getProjectKey().equalsIgnoreCase(newKey) && projectRepository.existsByProjectKeyIgnoreCase(newKey)) {
            throw new BadRequestException("Project key '" + newKey + "' already exists");
        }
        project.setProjectKey(newKey);
        project.setName(dto.getName().trim());
        project.setDescription(dto.getDescription());

        Project saved = projectRepository.save(project);
        auditService.log("PROJECT", saved.getId(), saved.getProjectKey(), "UPDATED",
                "Updated project " + saved.getProjectKey());
        return toDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        String key = project.getProjectKey();
        projectRepository.delete(project);
        auditService.log("PROJECT", id, key, "DELETED", "Deleted project " + key);
    }

    private ProjectDTO toDto(Project p) {
        ProjectDTO dto = new ProjectDTO();
        dto.setId(p.getId());
        dto.setProjectKey(p.getProjectKey());
        dto.setName(p.getName());
        dto.setDescription(p.getDescription());
        dto.setCreatedBy(p.getCreatedBy().getUsername());
        dto.setCreatedAt(p.getCreatedAt());
        dto.setRequirementCount(requirementRepository.countByProjectId(p.getId()));
        return dto;
    }
}
