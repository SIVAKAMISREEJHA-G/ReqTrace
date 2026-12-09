let matrixRows = [];

document.addEventListener('DOMContentLoaded', async () => {
    const user = await initAppShell('traceability', 'Traceability Matrix');
    if (!user) return;

    const projectFilter = document.getElementById('projectFilter');
    await populateProjectFilter(projectFilter, true, () => loadMatrix());

    document.getElementById('healthFilter').addEventListener('change', renderMatrix);
    document.getElementById('exportCsvBtn').addEventListener('click', () => {
        const pid = document.getElementById('projectFilter').value;
        const qs = pid ? `?projectId=${encodeURIComponent(pid)}` : '';
        window.location.href = `/api/export/traceability.csv${qs}`;
    });

    await loadMatrix();
});

async function loadMatrix() {
    const pid = document.getElementById('projectFilter').value;
    const qs = pid ? `?projectId=${encodeURIComponent(pid)}` : '';
    try {
        matrixRows = await api.get(`/api/traceability${qs}`);
        renderMatrix();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderMatrix() {
    const healthFilter = document.getElementById('healthFilter').value;
    const rows = healthFilter
        ? matrixRows.filter(r => r.coverageHealth === healthFilter)
        : matrixRows;

    const tbody = document.getElementById('matrixBody');
    if (!rows.length) {
        tbody.innerHTML = '<tr><td colspan="5" class="empty-state">No rows match the selected filters.</td></tr>';
        return;
    }

    tbody.innerHTML = rows.map(row => {
        const cellClass = row.coverageHealth === 'FAILING'
            ? 'cell-failing'
            : (row.coverageHealth === 'UNCOVERED' ? 'cell-uncovered' : 'cell-covered');

        const testsHtml = row.testCases.length
            ? row.testCases.map(t => `
                <div style="display:flex; align-items:center; justify-content:space-between; gap:8px; margin-bottom:4px;">
                    <span><span class="mono" style="font-weight:600;">${escapeHtml(t.tcCode)}</span> ${escapeHtml(t.title)}</span>
                    ${statusBadge(t.resultStatus)}
                </div>`).join('')
            : '<span class="text-muted" style="font-style:italic;">No test cases linked</span>';

        const bugsHtml = row.bugs.length
            ? row.bugs.map(b => `
                <div style="display:flex; align-items:center; justify-content:space-between; gap:8px; margin-bottom:4px;">
                    <span><span class="mono" style="font-weight:600;">${escapeHtml(b.bugCode)}</span> ${escapeHtml(b.title)}</span>
                    <span>${statusBadge(b.severity)} ${statusBadge(b.status)}</span>
                </div>`).join('')
            : '<span class="text-muted">None</span>';

        return `
            <tr>
                <td class="${cellClass}">
                    <div style="display:flex; align-items:center; gap:6px; margin-bottom:3px;">
                        <a href="/requirement-detail.html?id=${row.requirementId}" class="mono" style="font-weight:700;">${escapeHtml(row.reqCode)}</a>
                        <span class="badge badge-neutral">${escapeHtml(row.projectKey)}</span>
                    </div>
                    <div style="font-weight:500;">${escapeHtml(row.title)}</div>
                </td>
                <td>
                    <div style="display:flex; flex-direction:column; gap:5px; align-items:flex-start;">
                        ${statusBadge(row.priority)}
                        ${statusBadge(row.status)}
                    </div>
                </td>
                <td>${testsHtml}</td>
                <td>${bugsHtml}</td>
                <td>${statusBadge(row.coverageHealth)}</td>
            </tr>
        `;
    }).join('');
}
