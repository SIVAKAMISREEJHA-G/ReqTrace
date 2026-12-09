let tcProjects = [];
let tcRequirements = [];

document.addEventListener('DOMContentLoaded', async () => {
    const user = await initAppShell('testcases', 'Test Cases');
    if (!user) return;

    const projectFilter = document.getElementById('projectFilter');
    tcProjects = await populateProjectFilter(projectFilter, true, () => loadTestCases());
    tcRequirements = await api.get('/api/requirements');

    const testProject = document.getElementById('testProject');
    testProject.innerHTML = tcProjects.map(p =>
        `<option value="${p.id}">${escapeHtml(p.projectKey)} — ${escapeHtml(p.name)}</option>`
    ).join('');
    testProject.addEventListener('change', populateLinkableReqs);

    if (hasRole('ADMIN', 'TESTER')) {
        const btn = document.getElementById('newTestBtn');
        btn.classList.remove('hidden');
        btn.addEventListener('click', openCreateTestModal);
    }

    document.getElementById('resultFilter').addEventListener('change', loadTestCases);
    document.getElementById('testForm').addEventListener('submit', saveTestCase);

    await loadTestCases();
});

function populateLinkableReqs() {
    const pid = Number(document.getElementById('testProject').value);
    const sel = document.getElementById('testReqLinks');
    const filtered = tcRequirements.filter(r => r.projectId === pid);
    sel.innerHTML = filtered.map(r =>
        `<option value="${r.id}">${escapeHtml(r.reqCode)} — ${escapeHtml(r.title)}</option>`
    ).join('');
}

async function loadTestCases() {
    const params = new URLSearchParams();
    const pid = document.getElementById('projectFilter').value;
    const res = document.getElementById('resultFilter').value;
    if (pid) params.set('projectId', pid);
    if (res) params.set('resultStatus', res);

    const tbody = document.getElementById('testCasesTableBody');
    try {
        const list = await api.get(`/api/testcases?${params.toString()}`);
        if (!list.length) {
            tbody.innerHTML = '<tr><td colspan="6" class="empty-state">No test cases found.</td></tr>';
            return;
        }
        const canEdit = hasRole('ADMIN', 'TESTER');
        tbody.innerHTML = list.map(tc => {
            const reqBadges = (tc.linkedRequirements || []).map(r =>
                `<a href="/requirement-detail.html?id=${r.id}" class="badge badge-primary mono" style="margin:2px;">${escapeHtml(r.reqCode)}</a>`
            ).join('') || '<span class="text-muted">Unlinked</span>';

            const resultCell = canEdit
                ? `<select class="select" style="width:auto; padding:4px 8px; font-size:12px;" onchange="changeTestResult(${tc.id}, this.value)">
                        <option value="PASS" ${tc.resultStatus === 'PASS' ? 'selected' : ''}>PASS</option>
                        <option value="FAIL" ${tc.resultStatus === 'FAIL' ? 'selected' : ''}>FAIL</option>
                        <option value="NOT_RUN" ${tc.resultStatus === 'NOT_RUN' ? 'selected' : ''}>NOT_RUN</option>
                   </select>`
                : statusBadge(tc.resultStatus);

            return `
                <tr>
                    <td class="mono" style="font-weight:600;">${escapeHtml(tc.tcCode)}</td>
                    <td><span class="badge badge-neutral">${escapeHtml(tc.projectKey)}</span></td>
                    <td>
                        <div style="font-weight:600;">${escapeHtml(tc.title)}</div>
                        <div class="text-secondary" style="font-size:12px; white-space:pre-line; margin-top:4px;">${escapeHtml(tc.steps)}</div>
                        <div class="text-muted" style="font-size:12px; margin-top:3px;"><strong>Expected:</strong> ${escapeHtml(tc.expectedResult)}</div>
                    </td>
                    <td>${reqBadges}</td>
                    <td>${resultCell}</td>
                    <td>
                        ${canEdit ? `<button class="btn btn-ghost btn-sm" onclick='openEditTestModal(${JSON.stringify(tc)})'>Edit</button>` : '—'}
                    </td>
                </tr>
            `;
        }).join('');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function changeTestResult(id, resultStatus) {
    try {
        await api.patch(`/api/testcases/${id}/result`, { resultStatus });
        showToast(`Updated result to ${resultStatus}`);
    } catch (err) {
        showToast(err.message, 'error');
        await loadTestCases();
    }
}

function openCreateTestModal() {
    document.getElementById('testId').value = '';
    document.getElementById('testTitle').value = '';
    document.getElementById('testSteps').value = '';
    document.getElementById('testExpected').value = '';
    document.getElementById('testResultStatus').value = 'NOT_RUN';
    document.getElementById('linkReqsGroup').classList.remove('hidden');
    document.getElementById('testModalTitle').textContent = 'New Test Case';
    const pid = document.getElementById('projectFilter').value;
    if (pid) document.getElementById('testProject').value = pid;
    populateLinkableReqs();
    openModal('testModal');
}

function openEditTestModal(tc) {
    document.getElementById('testId').value = tc.id;
    document.getElementById('testProject').value = tc.projectId;
    document.getElementById('testTitle').value = tc.title;
    document.getElementById('testSteps').value = tc.steps;
    document.getElementById('testExpected').value = tc.expectedResult;
    document.getElementById('testResultStatus').value = tc.resultStatus;
    document.getElementById('linkReqsGroup').classList.add('hidden');
    document.getElementById('testModalTitle').textContent = `Edit ${tc.tcCode}`;
    openModal('testModal');
}

async function saveTestCase(e) {
    e.preventDefault();
    const id = document.getElementById('testId').value;
    const selectedReqs = Array.from(document.getElementById('testReqLinks').selectedOptions).map(o => Number(o.value));
    const payload = {
        projectId: Number(document.getElementById('testProject').value),
        title: document.getElementById('testTitle').value.trim(),
        steps: document.getElementById('testSteps').value.trim(),
        expectedResult: document.getElementById('testExpected').value.trim(),
        resultStatus: document.getElementById('testResultStatus').value,
        linkedRequirementIds: selectedReqs
    };
    try {
        if (id) {
            await api.put(`/api/testcases/${id}`, payload);
            showToast('Test case updated');
        } else {
            await api.post('/api/testcases', payload);
            showToast('Test case created');
        }
        closeModal('testModal');
        await loadTestCases();
    } catch (err) {
        showToast(err.message, 'error');
    }
}
