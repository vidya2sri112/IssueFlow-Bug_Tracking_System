// ============================================================
//  IssueFlow – Navigation, Modal, Toast, Validation helpers
// ============================================================

const Navigation = {
    init() {
        this.applyUserInfo();
        this.applyRoleVisibility();
        this.setupDropdown();
        this.setupLogout();
    },

    applyUserInfo() {
        const user = Auth.current();
        if (!user) return;
        const initial = user.name.charAt(0).toUpperCase();
        document.querySelectorAll('.user-avatar').forEach(el => el.textContent = initial);
        document.querySelectorAll('.uname').forEach(el => el.textContent = user.name);
        document.querySelectorAll('.uname-nav').forEach(el => el.textContent = user.name);
        document.querySelectorAll('.urole').forEach(el => el.textContent = user.role);

        // Role badge in sidebar/header
        document.querySelectorAll('.urole-badge').forEach(el => {
            el.textContent = user.role;
            el.className = 'urole-badge badge ' + getRoleBadge(user.role);
        });
    },

    applyRoleVisibility() {
        const user = Auth.current();
        if (!user) return;
        // data-role="Admin,Tester" means those roles see it; others don't
        document.querySelectorAll('[data-role]').forEach(el => {
            const allowed = el.getAttribute('data-role').split(',').map(r => r.trim());
            el.style.display = allowed.includes(user.role) ? '' : 'none';
        });
        // data-hide-role="Developer" means that role does NOT see it
        document.querySelectorAll('[data-hide-role]').forEach(el => {
            const hidden = el.getAttribute('data-hide-role').split(',').map(r => r.trim());
            el.style.display = hidden.includes(user.role) ? 'none' : '';
        });
    },

    setupDropdown() {
        const userBtn  = document.querySelector('.topnav-user');
        const dropdown = document.querySelector('.user-dropdown');
        if (!userBtn || !dropdown) return;
        userBtn.addEventListener('click', e => {
            e.stopPropagation();
            dropdown.classList.toggle('open');
        });
        document.addEventListener('click', () => dropdown.classList.remove('open'));
    },

    setupLogout() {
        document.querySelectorAll('.js-logout').forEach(btn => {
            btn.addEventListener('click', e => {
                e.preventDefault();
                Auth.logout();
            });
        });
    },

    setActive(filename) {
        document.querySelectorAll('.sidebar-item, .topnav-links a').forEach(a => {
            const href = (a.getAttribute('href') || '');
            a.classList.toggle('active', !!(filename && href.includes(filename)));
        });
    }
};

// ── Modal ──────────────────────────────────────────────────
const Modal = {
    open(id)   { const m = document.getElementById(id); if (m) { m.classList.add('show');    document.body.style.overflow = 'hidden'; } },
    close(id)  { const m = document.getElementById(id); if (m) { m.classList.remove('show'); document.body.style.overflow = ''; } },
    closeAll() { document.querySelectorAll('.modal.show').forEach(m => m.classList.remove('show')); document.body.style.overflow = ''; },
    setup() {
        document.querySelectorAll('[data-modal-close]').forEach(btn => {
            btn.addEventListener('click', () => { const m = btn.closest('.modal'); if (m) { m.classList.remove('show'); document.body.style.overflow = ''; } });
        });
        document.querySelectorAll('.modal').forEach(m => {
            m.addEventListener('click', e => { if (e.target === m) { m.classList.remove('show'); document.body.style.overflow = ''; } });
        });
    }
};

// ── Toast ──────────────────────────────────────────────────
const Toast = {
    show(message, type = 'info', duration = 3500) {
        document.querySelectorAll('.toast-msg').forEach(t => t.remove());
        const el = document.createElement('div');
        el.className = `toast-msg toast-${type}`;
        el.innerHTML = `<span class="toast-icon">${{success:'✓',error:'✕',info:'ℹ',warning:'⚠'}[type]||'ℹ'}</span><span>${message}</span>`;
        document.body.appendChild(el);
        requestAnimationFrame(() => el.classList.add('visible'));
        setTimeout(() => { el.classList.remove('visible'); setTimeout(() => el.remove(), 300); }, duration);
    }
};

// ── Validation ─────────────────────────────────────────────
const Validation = {
    email(v)        { return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v); },
    required(v)     { return v != null && String(v).trim().length > 0; },
    minLength(v, n) { return v && v.length >= n; },
    match(a, b)     { return a === b; }
};

// ── Init on DOM ready ──────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
    seedData();
    Navigation.init();
    Modal.setup();
    // Auth guard: redirect to login if not authenticated (except login page itself)
    const path = window.location.pathname;
    const isLoginPage = path.endsWith('index.html') || path.endsWith('/issueflow/') || path.endsWith('/issueflow') || path === '/' || path === '';
    if (!isLoginPage) {
        if (!Auth.current()) window.location.replace('../index.html');
    }
});
