package com.reqtrace.service;

import com.reqtrace.model.Requirement;
import com.reqtrace.model.RequirementVersion;
import com.reqtrace.model.User;
import com.reqtrace.model.enums.Priority;
import com.reqtrace.model.enums.RequirementStatus;
import com.reqtrace.repository.RequirementVersionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VersionServiceTest {

    @Mock
    private RequirementVersionRepository versionRepository;

    @InjectMocks
    private VersionService versionService;

    @Test
    void createInitialVersion_setsVersionOne() {
        User author = new User();
        author.setId(1L);
        author.setUsername("analyst");

        Requirement req = new Requirement();
        req.setId(10L);
        req.setTitle("Cart Sync");
        req.setDescription("Sync cart across devices");
        req.setPriority(Priority.HIGH);
        req.setStatus(RequirementStatus.DRAFT);

        when(versionRepository.save(any(RequirementVersion.class))).thenAnswer(inv -> inv.getArgument(0));

        RequirementVersion saved = versionService.createInitialVersion(req, author);

        assertEquals(1, req.getCurrentVersion());
        assertEquals(1, saved.getVersionNumber());
        assertEquals("Initial version", saved.getChangeSummary());
        assertEquals("Cart Sync", saved.getTitle());
        assertEquals(author, saved.getChangedBy());
        verify(versionRepository).save(any(RequirementVersion.class));
    }

    @Test
    void saveNewVersion_incrementsVersionNumberAutomatically() {
        User editor = new User();
        editor.setId(2L);
        editor.setUsername("analyst");

        Requirement req = new Requirement();
        req.setId(10L);
        req.setTitle("Updated Cart Sync");
        req.setDescription("Retain cart for 30 days");
        req.setPriority(Priority.HIGH);
        req.setStatus(RequirementStatus.APPROVED);
        req.setCurrentVersion(2);

        ArgumentCaptor<RequirementVersion> captor = ArgumentCaptor.forClass(RequirementVersion.class);
        when(versionRepository.save(captor.capture())).thenAnswer(inv -> inv.getArgument(0));

        RequirementVersion saved = versionService.saveNewVersion(req, editor, "Extended retention to 30 days");

        assertEquals(3, req.getCurrentVersion());
        assertEquals(3, saved.getVersionNumber());
        assertEquals("Extended retention to 30 days", captor.getValue().getChangeSummary());
        assertEquals("Retain cart for 30 days", captor.getValue().getDescription());
        assertEquals(editor, captor.getValue().getChangedBy());
    }
}
