package com.reqtrace.service;

import com.reqtrace.dto.ClarificationDTO;
import com.reqtrace.exception.BadRequestException;
import com.reqtrace.exception.ResourceNotFoundException;
import com.reqtrace.model.Clarification;
import com.reqtrace.model.Requirement;
import com.reqtrace.model.User;
import com.reqtrace.model.enums.ClarificationStatus;
import com.reqtrace.repository.ClarificationRepository;
import com.reqtrace.repository.RequirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClarificationService {

    private final ClarificationRepository clarificationRepository;
    private final RequirementRepository requirementRepository;
    private final AuthService authService;
    private final AuditService auditService;

    public ClarificationService(ClarificationRepository clarificationRepository,
                                RequirementRepository requirementRepository,
                                AuthService authService,
                                AuditService auditService) {
        this.clarificationRepository = clarificationRepository;
        this.requirementRepository = requirementRepository;
        this.authService = authService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ClarificationDTO> getForRequirement(Long requirementId) {
        if (!requirementRepository.existsById(requirementId)) {
            throw new ResourceNotFoundException("Requirement not found with id: " + requirementId);
        }
        return clarificationRepository.findByRequirementIdOrderByAskedAtAsc(requirementId)
                .stream()
                .map(ClarificationDTO::fromEntity)
                .toList();
    }

    @Transactional
    public ClarificationDTO askQuestion(Long requirementId, String question) {
        if (question == null || question.isBlank()) {
            throw new BadRequestException("Clarification question cannot be empty");
        }
        Requirement req = requirementRepository.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found with id: " + requirementId));
        User user = authService.getCurrentUserEntity();

        Clarification c = new Clarification();
        c.setRequirement(req);
        c.setQuestion(question.trim());
        c.setStatus(ClarificationStatus.OPEN);
        c.setAskedBy(user);

        Clarification saved = clarificationRepository.save(c);
        auditService.log("CLARIFICATION", saved.getId(), req.getReqCode(), "CREATED",
                "Raised clarification on " + req.getReqCode());
        return ClarificationDTO.fromEntity(saved);
    }

    @Transactional
    public ClarificationDTO answer(Long clarificationId, String answer) {
        if (answer == null || answer.isBlank()) {
            throw new BadRequestException("Answer text cannot be empty");
        }
        Clarification c = clarificationRepository.findById(clarificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Clarification not found with id: " + clarificationId));
        User user = authService.getCurrentUserEntity();

        c.setAnswer(answer.trim());
        c.setStatus(ClarificationStatus.ANSWERED);
        c.setAnsweredBy(user);
        c.setAnsweredAt(LocalDateTime.now());

        Clarification saved = clarificationRepository.save(c);
        auditService.log("CLARIFICATION", saved.getId(), saved.getRequirement().getReqCode(), "ANSWERED",
                "Answered clarification #" + saved.getId() + " on " + saved.getRequirement().getReqCode());
        return ClarificationDTO.fromEntity(saved);
    }

    @Transactional
    public ClarificationDTO close(Long clarificationId) {
        Clarification c = clarificationRepository.findById(clarificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Clarification not found with id: " + clarificationId));
        c.setStatus(ClarificationStatus.CLOSED);
        Clarification saved = clarificationRepository.save(c);
        auditService.log("CLARIFICATION", saved.getId(), saved.getRequirement().getReqCode(), "CLOSED",
                "Closed clarification #" + saved.getId() + " on " + saved.getRequirement().getReqCode());
        return ClarificationDTO.fromEntity(saved);
    }
}
