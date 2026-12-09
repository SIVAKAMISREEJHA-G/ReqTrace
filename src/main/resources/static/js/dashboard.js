let coverageChartInstance = null;
let statusChartInstance = null;
let testChartInstance = null;

document.addEventListener('DOMContentLoaded', async () => {
    const user = await initAppShell('dashboard', 'Coverage Dashboard');
    if (!user) return;

    const projectFilter = document.getElementById('projectFilter');
    await populateProjectFilter(projectFilter, true, (pid) => loadDashboard(pid));
    await loadDashboard(projectFilter.value);
});

async function loadDashboard(projectId) {
    try {
        const qs = projectId ? `?projectId=${encodeURIComponent(projectId)}` : '';
        const data = await api.get(`/api/dashboard/summary${qs}`);

        document.getElementById('coverageHeadline').textContent =
            `${data.coveredRequirements} of ${data.totalRequirements} requirements tested, ${data.uncoveredRequirements} uncovered`;
        document.getElementById('coverageSubline').textContent =
            `${data.passedTestCases} of ${data.totalTestCases} test cases passing • ${data.openBugs} open defect(s)`;
        document.getElementById('coveragePercentText').textContent = `${data.coveragePercentage}%`;
        document.getElementById('coverageProgressBar').style.width = `${data.coveragePercentage}%`;

        document.getElementById('kpiTotalReqs').textContent = data.totalRequirements;
        document.getElementById('kpiCoveredReqs').textContent = data.coveredRequirements;
        document.getElementById('kpiUncoveredReqs').textContent = data.uncoveredRequirements;
        document.getElementById('kpiTestsPassedPct').textContent = `${data.testsPassedPercentage}%`;
        document.getElementById('kpiTestsPassedSub').textContent = `${data.passedTestCases} of ${data.totalTestCases} passing`;
        document.getElementById('kpiOpenBugs').textContent = data.openBugs;
        document.getElementById('kpiBugsSub').textContent = `${data.fixedBugs} fixed / ${data.closedBugs} closed`;

        renderCharts(data);
        renderUncoveredTable(data.uncoveredList || []);
    } catch (err) {
        showToast(err.message || 'Failed to load dashboard summary', 'error');
    }
}

function renderCharts(data) {
    if (typeof Chart === 'undefined') return;

    if (coverageChartInstance) coverageChartInstance.destroy();
    if (statusChartInstance) statusChartInstance.destroy();
    if (testChartInstance) testChartInstance.destroy();

    const covCtx = document.getElementById('coverageDoughnutChart').getContext('2d');
    coverageChartInstance = new Chart(covCtx, {
        type: 'doughnut',
        data: {
            labels: ['Covered', 'Uncovered'],
            datasets: [{
                data: [data.coveredRequirements, data.uncoveredRequirements],
                backgroundColor: ['#10b981', '#f59e0b'],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: '66%',
            plugins: { legend: { position: 'bottom' } }
        }
    });

    const statusKeys = ['DRAFT', 'UNDER_REVIEW', 'APPROVED', 'IMPLEMENTED', 'VERIFIED'];
    const statusValues = statusKeys.map(k => (data.requirementsByStatus && data.requirementsByStatus[k]) || 0);
    const stCtx = document.getElementById('statusBarChart').getContext('2d');
    statusChartInstance = new Chart(stCtx, {
        type: 'bar',
        data: {
            labels: ['Draft', 'Review', 'Approved', 'Implemented', 'Verified'],
            datasets: [{
                label: 'Requirements',
                data: statusValues,
                backgroundColor: ['#94a3b8', '#f59e0b', '#6366f1', '#3b82f6', '#10b981'],
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
        }
    });

    const tr = data.testResultsBreakdown || {};
    const testCtx = document.getElementById('testResultsChart').getContext('2d');
    testChartInstance = new Chart(testCtx, {
        type: 'bar',
        data: {
            labels: ['PASS', 'FAIL', 'NOT_RUN'],
            datasets: [{
                label: 'Test Cases',
                data: [tr.PASS || 0, tr.FAIL || 0, tr.NOT_RUN || 0],
                backgroundColor: ['#10b981', '#ef4444', '#f59e0b'],
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
        }
    });
}

function renderUncoveredTable(list) {
    const tbody = document.getElementById('uncoveredTableBody');
    if (!list.length) {
        tbody.innerHTML = '<tr><td colspan="6" class="empty-state">All requirements are covered by at least one test case.</td></tr>';
        return;
    }
    tbody.innerHTML = list.map(r => `
        <tr>
            <td class="mono"><a href="/requirement-detail.html?id=${r.id}">${escapeHtml(r.reqCode)}</a></td>
            <td><span class="badge badge-neutral">${escapeHtml(r.projectKey)}</span></td>
            <td><a href="/requirement-detail.html?id=${r.id}" style="font-weight:500;">${escapeHtml(r.title)}</a></td>
            <td>${statusBadge(r.priority)}</td>
            <td>${statusBadge(r.status)}</td>
            <td><a href="/requirement-detail.html?id=${r.id}" class="btn btn-secondary btn-sm">Inspect &amp; Link</a></td>
        </tr>
    `).join('');
}
