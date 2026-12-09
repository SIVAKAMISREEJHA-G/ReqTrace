function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function formatDate(iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    if (isNaN(d.getTime())) return iso;
    return d.toLocaleString(undefined, {
        month: 'short', day: 'numeric', year: 'numeric',
        hour: '2-digit', minute: '2-digit'
    });
}

function statusBadge(status) {
    const map = {
        VERIFIED: 'badge-success',
        PASS: 'badge-success',
        CLOSED: 'badge-success',
        COVERED: 'badge-success',
        FIXED: 'badge-info',
        IMPLEMENTED: 'badge-info',
        ANSWERED: 'badge-info',
        APPROVED: 'badge-primary',
        UNDER_REVIEW: 'badge-warning',
        NOT_RUN: 'badge-warning',
        UNCOVERED: 'badge-warning',
        MEDIUM: 'badge-warning',
        DRAFT: 'badge-neutral',
        LOW: 'badge-neutral',
        FAIL: 'badge-danger',
        FAILING: 'badge-danger',
        OPEN: 'badge-danger',
        HIGH: 'badge-danger',
        CRITICAL: 'badge-danger'
    };
    const cls = map[status] || 'badge-neutral';
    return `<span class="badge ${cls}">${escapeHtml(status)}</span>`;
}

function showToast(message, type = 'success') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.innerHTML = `<span>${escapeHtml(message)}</span>`;
    container.appendChild(toast);
    setTimeout(() => {
        toast.remove();
    }, 4200);
}

function getSelectedProjectId() {
    const val = localStorage.getItem('reqtrace_project_id');
    return val && val !== '' ? val : '';
}

function setSelectedProjectId(projectId) {
    if (projectId) {
        localStorage.setItem('reqtrace_project_id', String(projectId));
    } else {
        localStorage.removeItem('reqtrace_project_id');
    }
}

async function populateProjectFilter(selectEl, includeAll = true, onChangeCallback = null) {
    if (!selectEl) return [];
    const projects = await api.get('/api/projects');
    const saved = getSelectedProjectId();
    selectEl.innerHTML = includeAll ? '<option value="">All Projects</option>' : '';
    projects.forEach(p => {
        const opt = document.createElement('option');
        opt.value = p.id;
        opt.textContent = `${p.projectKey} — ${p.name}`;
        if (saved && String(p.id) === String(saved)) opt.selected = true;
        selectEl.appendChild(opt);
    });
    if (onChangeCallback) {
        selectEl.addEventListener('change', () => {
            setSelectedProjectId(selectEl.value);
            onChangeCallback(selectEl.value);
        });
    }
    return projects;
}

function openModal(id) {
    const el = document.getElementById(id);
    if (el) el.classList.remove('hidden');
}

function closeModal(id) {
    const el = document.getElementById(id);
    if (el) el.classList.add('hidden');
}
