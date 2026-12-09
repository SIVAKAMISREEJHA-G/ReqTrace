package com.reqtrace.service;

import com.reqtrace.dto.RequirementVersionDTO;
import com.reqtrace.model.Requirement;
import com.reqtrace.model.RequirementVersion;
import com.reqtrace.model.User;
import com.reqtrace.repository.RequirementVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VersionService {

    private final RequirementVersionRepository versionRepository;

    public VersionService(RequirementVersionRepository versionRepository) {
        this.versionRepository = versionRepository;
    }

    @Transactional
    public RequirementVersion createInitialVersion(Requirement requirement, User author) {
        requirement.setCurrentVersion(1);
        RequirementVersion version = buildSnapshot(requirement, 1, author, "Initial version");
        return versionRepository.save(version);
    }

    @Transactional
    public RequirementVersion saveNewVersion(Requirement requirement, User changedBy, String changeSummary) {
        int current = requirement.getCurrentVersion() != null ? requirement.getCurrentVersion() : 0;
        int nextVersion = current + 1;
        requirement.setCurrentVersion(nextVersion);

        String summary = (changeSummary != null && !changeSummary.isBlank())
                ? changeSummary.trim()
                : "Updated requirement to v" + nextVersion;

        RequirementVersion version = buildSnapshot(requirement, nextVersion, changedBy, summary);
        return versionRepository.save(version);
    }

    @Transactional(readOnly = true)
    public List<RequirementVersionDTO> getVersionHistory(Long requirementId) {
        return versionRepository.findByRequirementIdOrderByVersionNumberDesc(requirementId)
                .stream()
                .map(RequirementVersionDTO::fromEntity)
                .toList();
    }

    private RequirementVersion buildSnapshot(Requirement req, int versionNumber, User user, String summary) {
        RequirementVersion rv = new RequirementVersion();
        rv.setRequirement(req);
        rv.setVersionNumber(versionNumber);
        rv.setTitle(req.getTitle());
        rv.setDescription(req.getDescription());
        rv.setPriority(req.getPriority());
        rv.setStatus(req.getStatus());
        rv.setChangeSummary(summary);
        rv.setChangedBy(user);
        return rv;
    }
}
