let allProjects = [];
let searchTimeout = null;

document.addEventListener('DOMContentLoaded', async () => {
    const user = await initAppShell('requirements', 'Requirements');
    if (!user) return;

    const projectFilter = document.getElementById('projectFilter');
    allProjects = await populateProjectFilter(projectFilter, true, () => loadRequirements());

    const reqProjectSelect = document.getElementById('reqProject');
    reqProjectSelect.innerHTML = allProjects.map(p =>
        `<option value="${p.id}">${escapeHtml(p.projectKey)} — ${escapeHtml(p.name)}</option>`
    ).join('');

    if (hasRole('ADMIN', 'ANALYST')) {
        const newBtn = document.getElementById('newReqBtn');
        newBtn.classList.remove('hidden');
        newBtn.addEventListener('click', openCreateRequirementModal);
    }

    document.getElementById('statusFilter').addEventListener('change', loadRequirements);
    document.getElementById('priorityFilter').addEventListener('change', loadRequirements);
    document.getElementById('keywordFilter').addEventListener('input', () => {
        clearTimeout(searchTimeout);
        searchTimeout = setTimeout(loadRequirements, 220);
    });

    document.getElementById('reqForm').addEventListener('submit', saveRequirement);
    await loadRequirements();
});

async function loadRequirements() {
    const params = new URLSearchParams();
    const pid = document.getElementById('projectFilter').value;
    const st = document.getElementById('statusFilter').value;
    const pr = document.getElementById('priorityFilter').value;
    const kw = document.getElementById('keywordFilter').value.trim();

    if (pid) params.set('projectId', pid);
    if (st) params.set('status', st);
    if (pr) params.set('priority', pr);
    if (kw) params.set('keyword', kw);

    const tbody = document.getElementById('requirementsTableBody');
    try {
        const rows = await api.get(`/api/requirements?${params.toString()}`);
        if (!rows.length) {
            tbody.innerHTML = '<tr><td colspan="10" class="empty-state">No requirements match the selected filters.</td></tr>';
            return;
        }
        tbody.innerHTML = rows.map(r => `
            <tr>
                <td class="mono"><a href="/requirement-detail.html?id=${r.id}" style="font-weight:600;">${escapeHtml(r.reqCode)}</a></td>
                <td><span class="badge badge-neutral">${escapeHtml(r.projectKey)}</span></td>
                <td>
                    <a href="/requirement-detail.html?id=${r.id}" style="font-weight:500; color:var(--text-primary);">${escapeHtml(r.title)}</a>
                </td>
                <td>${statusBadge(r.priority)}</td>
                <td>${statusBadge(r.status)}</td>
                <td class="mono">v${r.currentVersion}</td>
                <td>${r.linkedTestCount}</td>
                <td>${r.openBugCount > 0 ? `<span class="badge badge-danger">${r.openBugCount} open</span>` : '<span class="text-muted">0</span>'}</td>
                <td>${statusBadge(r.coverageHealth)}</td>
                <td>
                    <div style="display:flex; gap:6px;">
                        <a href="/requirement-detail.html?id=${r.id}" class="btn btn-secondary btn-sm">Details</a>
                        ${hasRole('ADMIN', 'ANALYST') ? `<button class="btn btn-ghost btn-sm" onclick='openEditRequirementModal(${JSON.stringify(r)})'>Edit</button>` : ''}
                    </div>
                </td>
            </tr>
        `).join('');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function openCreateRequirementModal() {
    document.getElementById('reqId').value = '';
    document.getElementById('reqTitle').value = '';
    document.getElementById('reqDesc').value = '';
    document.getElementById('reqPriority').value = 'MEDIUM';
    document.getElementById('reqChangeSummary').value = '';
    document.getElementById('changeSummaryGroup').classList.add('hidden');
    document.getElementById('reqModalTitle').textContent = 'New Requirement';
    const selectedPid = document.getElementById('projectFilter').value;
    if (selectedPid) document.getElementById('reqProject').value = selectedPid;
    openModal('reqModal');
}

function openEditRequirementModal(req) {
    document.getElementById('reqId').value = req.id;
    document.getElementById('reqProject').value = req.projectId;
    document.getElementById('reqTitle').value = req.title;
    document.getElementById('reqDesc').value = req.description;
    document.getElementById('reqPriority').value = req.priority;
    document.getElementById('reqChangeSummary').value = '';
    document.getElementById('changeSummaryGroup').classList.remove('hidden');
    document.getElementById('reqModalTitle').textContent = `Edit ${req.reqCode} (Creates v${req.currentVersion + 1})`;
    openModal('reqModal');
}

async function saveRequirement(e) {
    e.preventDefault();
    const id = document.getElementById('reqId').value;
    const payload = {
        projectId: Number(document.getElementById('reqProject').value),
        title: document.getElementById('reqTitle').value.trim(),
        description: document.getElementById('reqDesc').value.trim(),
        priority: document.getElementById('reqPriority').value,
        changeSummary: document.getElementById('reqChangeSummary').value.trim()
    };

    try {
        if (id) {
            await api.put(`/api/requirements/${id}`, payload);
            showToast('Requirement updated and new version saved');
        } else {
            await api.post('/api/requirements', payload);
            showToast('Requirement created');
        }
        closeModal('reqModal');
        await loadRequirements();
    } catch (err) {
        showToast(err.message, 'error');
    }
}
