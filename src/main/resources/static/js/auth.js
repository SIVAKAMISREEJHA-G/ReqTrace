window.currentUser = null;

async function initAppShell(activePage, pageTitle) {
    try {
        window.currentUser = await api.get('/api/auth/me');
    } catch (e) {
        window.location.href = '/login.html';
        return null;
    }

    const sidebar = document.getElementById('sidebar');
    if (sidebar) {
        sidebar.innerHTML = buildSidebarHtml(activePage, window.currentUser);
        const logoutBtn = document.getElementById('logoutBtn');
        if (logoutBtn) {
            logoutBtn.addEventListener('click', async () => {
                try {
                    await api.post('/api/auth/logout', {});
                } catch (_) {}
                window.location.href = '/login.html';
            });
        }
    }

    const titleEl = document.getElementById('topbarTitle');
    if (titleEl && pageTitle) {
        titleEl.textContent = pageTitle;
    }

    const mobileBtn = document.getElementById('mobileMenuBtn');
    if (mobileBtn && sidebar) {
        mobileBtn.addEventListener('click', () => {
            sidebar.classList.toggle('open');
        });
    }

    return window.currentUser;
}

function hasRole(...roles) {
    return window.currentUser && roles.includes(window.currentUser.role);
}

function buildSidebarHtml(activePage, user) {
    const initials = (user.fullName || user.username || 'U')
        .split(/\s+/)
        .map(w => w[0])
        .join('')
        .substring(0, 2)
        .toUpperCase();

    const navItem = (href, key, label, iconPath) => `
        <a href="${href}" class="nav-link ${activePage === key ? 'active' : ''}">
            <svg class="nav-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">${iconPath}</svg>
            <span>${label}</span>
        </a>`;

    return `
        <div class="sidebar-brand">
            <div class="brand-logo">RT</div>
            <div>
                <div class="brand-title">ReqTrace</div>
                <span class="brand-subtitle">Traceability &amp; QA</span>
            </div>
        </div>
        <nav class="sidebar-nav">
            <div class="nav-section-label">Overview</div>
            ${navItem('/dashboard.html', 'dashboard', 'Dashboard', '<rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/>')}
            ${navItem('/traceability.html', 'traceability', 'Traceability Matrix', '<path d="M3 3h18v18H3z"/><path d="M3 9h18"/><path d="M3 15h18"/><path d="M9 3v18"/>')}

            <div class="nav-section-label">Specifications</div>
            ${navItem('/projects.html', 'projects', 'Projects', '<path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/>')}
            ${navItem('/requirements.html', 'requirements', 'Requirements', '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/>')}

            <div class="nav-section-label">Verification</div>
            ${navItem('/testcases.html', 'testcases', 'Test Cases', '<polyline points="9 11 12 14 22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/>')}
            ${navItem('/bugs.html', 'bugs', 'Bugs & Defects', '<circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/>')}

            <div class="nav-section-label">Governance</div>
            ${navItem('/audit.html', 'audit', user.role === 'ADMIN' ? 'Audit & Users' : 'Audit Log', '<path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>')}
        </nav>
        <div class="sidebar-footer">
            <div class="user-card">
                <div class="user-avatar">${escapeHtml(initials)}</div>
                <div class="user-meta">
                    <div class="user-name">${escapeHtml(user.fullName)}</div>
                    <div class="user-role">${escapeHtml(user.role)}</div>
                </div>
            </div>
            <button id="logoutBtn" class="btn btn-secondary btn-sm" style="width:100%; background:#1e293b; border-color:#334155; color:#f8fafc;">
                Sign Out
            </button>
        </div>
    `;
}
