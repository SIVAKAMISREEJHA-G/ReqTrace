let allBugReqs = [];
let allBugTests = [];

document.addEventListener('DOMContentLoaded', async () => {
    const user = await initAppShell('bugs', 'Bugs & Defects');
    if (!user) return;

    const projectFilter = document.getElementById('projectFilter');
    await populateProjectFilter(projectFilter, true, () => loadBugs());

    [allBugReqs, allBugTests] = await Promise.all([
        api.get('/api/requirements'),
        api.get('/api/testcases')
    ]);

    const reqSel = document.getElementById('bugReq');
    reqSel.innerHTML = allBugReqs.map(r =>
        `<option value="${r.id}">${escapeHtml(r.reqCode)} — ${escapeHtml(r.title)}</option>`
    ).join('');

    const tcSel = document.getElementById('bugTestCase');
    tcSel.innerHTML = '<option value="">None</option>' + allBugTests.map(t =>
        `<option value="${t.id}">${escapeHtml(t.tcCode)} — ${escapeHtml(t.title)}</option>`
    ).join('');

    if (hasRole('ADMIN', 'TESTER')) {
        const btn = document.getElementById('newBugBtn');
        btn.classList.remove('hidden');
        btn.addEventListener('click', () => openModal('bugModal'));

        const preReqId = new URLSearchParams(window.location.search).get('reqId');
        if (preReqId) {
            reqSel.value = preReqId;
            openModal('bugModal');
        }
    }

    document.getElementById('statusFilter').addEventListener('change', loadBugs);
    document.getElementById('severityFilter').addEventListener('change', loadBugs);
    document.getElementById('bugForm').addEventListener('submit', createBug);

    await loadBugs();
});

async function loadBugs() {
    const params = new URLSearchParams();
    const pid = document.getElementById('projectFilter').value;
    const st = document.getElementById('statusFilter').value;
    const sev = document.getElementById('severityFilter').value;
    if (pid) params.set('projectId', pid);
    if (st) params.set('status', st);
    if (sev) params.set('severity', sev);

    const tbody = document.getElementById('bugsTableBody');
    try {
        const bugs = await api.get(`/api/bugs?${params.toString()}`);
        if (!bugs.length) {
            tbody.innerHTML = '<tr><td colspan="7" class="empty-state">No bugs match the selected filters.</td></tr>';
            return;
        }
        const canChange = hasRole('ADMIN', 'TESTER', 'ANALYST');
        tbody.innerHTML = bugs.map(b => `
            <tr>
                <td class="mono" style="font-weight:600;">${escapeHtml(b.bugCode)}</td>
                <td>
                    <div style="font-weight:600;">${escapeHtml(b.title)}</div>
                    ${b.description ? `<div class="text-secondary" style="font-size:12px; margin-top:3px;">${escapeHtml(b.description)}</div>` : ''}
                </td>
                <td class="mono"><a href="/requirement-detail.html?id=${b.requirementId}">${escapeHtml(b.reqCode)}</a></td>
                <td class="mono">${b.tcCode ? escapeHtml(b.tcCode) : '<span class="text-muted">—</span>'}</td>
                <td>${statusBadge(b.severity)}</td>
                <td>
                    ${canChange
                        ? `<select class="select" style="width:auto; padding:4px 8px; font-size:12px;" onchange="changeBugStatus(${b.id}, this.value)">
                                <option value="OPEN" ${b.status === 'OPEN' ? 'selected' : ''}>OPEN</option>
                                <option value="FIXED" ${b.status === 'FIXED' ? 'selected' : ''}>FIXED</option>
                                <option value="CLOSED" ${b.status === 'CLOSED' ? 'selected' : ''}>CLOSED</option>
                           </select>`
                        : statusBadge(b.status)}
                </td>
                <td style="font-size:12px;">
                    <div>${escapeHtml(b.reportedBy)}</div>
                    <div class="text-muted">${formatDate(b.createdAt)}</div>
                </td>
            </tr>
        `).join('');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function changeBugStatus(id, status) {
    try {
        await api.patch(`/api/bugs/${id}/status`, { status });
        showToast(`Bug status updated to ${status}`);
    } catch (err) {
        showToast(err.message, 'error');
        await loadBugs();
    }
}

async function createBug(e) {
    e.preventDefault();
    const tcVal = document.getElementById('bugTestCase').value;
    const payload = {
        title: document.getElementById('bugTitle').value.trim(),
        severity: document.getElementById('bugSeverity').value,
        requirementId: Number(document.getElementById('bugReq').value),
        testCaseId: tcVal ? Number(tcVal) : null,
        description: document.getElementById('bugDesc').value.trim()
    };
    try {
        await api.post('/api/bugs', payload);
        closeModal('bugModal');
        document.getElementById('bugForm').reset();
        showToast('Bug reported');
        await loadBugs();
    } catch (err) {
        showToast(err.message, 'error');
    }
}
