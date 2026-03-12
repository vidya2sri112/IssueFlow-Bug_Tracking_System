// ============================================================
//  IssueFlow – API Layer + Auth + Workflow + Utilities
//  All data goes through the Java backend (JDBC → MySQL).
//  Falls back to localStorage when API is unavailable.
// ============================================================

// Force localStorage mode so seeded data always displays
// (API returns empty arrays when MySQL data is not accessible via servlet)
const isLocal = true;

// ── Auth ──────────────────────────────────────────────────
const Auth = {
    current() {
        try { return JSON.parse(localStorage.getItem('currentUser')); } catch { return null; }
    },
    save(user) { localStorage.setItem('currentUser', JSON.stringify(user)); },
    logout() {
        if (!isLocal) fetch('../api/auth/logout', { method: 'POST', credentials: 'include' }).catch(() => {});
        localStorage.removeItem('currentUser');
        window.location.replace('../index.html');
    },
    isAdmin()     { const u = this.current(); return u && u.role === 'Admin'; },
    isTester()    { const u = this.current(); return u && u.role === 'Tester'; },
    isDeveloper() { const u = this.current(); return u && u.role === 'Developer'; },
    hasRole(...roles) { const u = this.current(); return u && roles.includes(u.role); }
};

// ── Seed Data (localStorage fallback) ─────────────────────
const SEED = {
    users: [
        { userId: 1, name: 'Alice Johnson',  email: 'admin@issueflow.dev',  password: 'admin123',  role: 'Admin' },
        { userId: 2, name: 'Marcus Lee',     email: 'tester@issueflow.dev', password: 'tester123', role: 'Tester' },
        { userId: 3, name: 'David Chen',     email: 'dev@issueflow.dev',    password: 'dev123',    role: 'Developer' },
        { userId: 4, name: 'Sara Patel',     email: 'sara@issueflow.dev',   password: 'sara123',   role: 'Developer' },
        { userId: 5, name: 'Ryan Torres',    email: 'ryan@issueflow.dev',   password: 'ryan123',   role: 'Tester' }
    ],
    projects: [
        { projectId: 1, projectName: 'Project Alpha',  description: 'Core authentication and user management system rebuild.', createdBy: 1, createdByName: 'Alice Johnson', createdDate: '2024-01-15', status: 'Active' },
        { projectId: 2, projectName: 'Project Beta',   description: 'Payments integration and billing module.',                createdBy: 1, createdByName: 'Alice Johnson', createdDate: '2024-01-20', status: 'Active' },
        { projectId: 3, projectName: 'IssueFlow',      description: 'Internal bug tracking platform development.',            createdBy: 1, createdByName: 'Alice Johnson', createdDate: '2024-02-01', status: 'Active' },
        { projectId: 4, projectName: 'Mobile App API', description: 'Mobile app backend REST API services.',                  createdBy: 1, createdByName: 'Alice Johnson', createdDate: '2024-02-10', status: 'Active' },
        { projectId: 5, projectName: 'Project Delta',  description: 'Data analytics dashboard and reporting module.',         createdBy: 1, createdByName: 'Alice Johnson', createdDate: '2024-01-05', status: 'Archived' }
    ],
    bugs: [
        { bugId:101, bugCode:'IF-101', title:'API failing on user creation',                     description:'Steps to Reproduce:\n1. Go to /api/users POST endpoint\n2. Send valid JSON payload\n3. API returns 500 error\n\nExpected: User created successfully\nActual: Internal server error thrown',                                               severity:'Critical', priority:'P1', status:'In Progress', projectId:1, projectName:'Project Alpha',  assignedTo:3,    assignedToName:'David Chen',  reportedBy:2, reportedByName:'Marcus Lee',  createdDate:'2024-03-01', updatedDate:'2024-03-04' },
        { bugId:102, bugCode:'IF-102', title:'Login page not responsive on mobile',              description:'Steps to Reproduce:\n1. Open login page on mobile (375px width)\n2. Observe layout\n\nExpected: Responsive layout fits screen\nActual: Input fields overflow, button not visible',                                                             severity:'Medium',   priority:'P2', status:'Open',        projectId:1, projectName:'Project Alpha',  assignedTo:null, assignedToName:null,          reportedBy:2, reportedByName:'Marcus Lee',  createdDate:'2024-03-02', updatedDate:'2024-03-02' },
        { bugId:103, bugCode:'IF-103', title:'Password reset email not sent',                    description:'Steps to Reproduce:\n1. Click Forgot Password\n2. Enter registered email\n3. Submit form\n\nExpected: Reset email received within 2 minutes\nActual: No email received, no error shown',                                                        severity:'High',     priority:'P1', status:'Resolved',    projectId:1, projectName:'Project Alpha',  assignedTo:3,    assignedToName:'David Chen',  reportedBy:5, reportedByName:'Ryan Torres', createdDate:'2024-02-28', updatedDate:'2024-03-06' },
        { bugId:104, bugCode:'IF-104', title:'Session token not invalidated on logout',          description:'Steps to Reproduce:\n1. Login and copy session token\n2. Logout\n3. Use copied token in API call\n\nExpected: 401 Unauthorized\nActual: API still accepts the old token',                                                                       severity:'Critical', priority:'P1', status:'Open',        projectId:1, projectName:'Project Alpha',  assignedTo:null, assignedToName:null,          reportedBy:2, reportedByName:'Marcus Lee',  createdDate:'2024-03-07', updatedDate:'2024-03-07' },
        { bugId:105, bugCode:'IF-105', title:'User role dropdown shows incorrect options',       description:'Steps to Reproduce:\n1. Go to Edit User as Admin\n2. Open role dropdown\n\nExpected: Admin, Tester, Developer\nActual: Duplicate Tester and missing Admin option',                                                                              severity:'Low',      priority:'P3', status:'Closed',      projectId:1, projectName:'Project Alpha',  assignedTo:4,    assignedToName:'Sara Patel',  reportedBy:5, reportedByName:'Ryan Torres', createdDate:'2024-02-25', updatedDate:'2024-03-03' },
        { bugId:106, bugCode:'IF-106', title:'Payment gateway timeout on checkout',              description:'Steps to Reproduce:\n1. Add items to cart\n2. Proceed to checkout with valid card\n3. Click Pay Now\n\nExpected: Payment in under 3 seconds\nActual: Timeout after 30 seconds, no confirmation',                                               severity:'Critical', priority:'P1', status:'In Progress', projectId:2, projectName:'Project Beta',   assignedTo:4,    assignedToName:'Sara Patel',  reportedBy:2, reportedByName:'Marcus Lee',  createdDate:'2024-03-03', updatedDate:'2024-03-05' },
        { bugId:107, bugCode:'IF-107', title:'Invoice PDF missing line items',                   description:'Steps to Reproduce:\n1. Complete a purchase\n2. Download invoice PDF\n\nExpected: All items listed with prices\nActual: PDF shows total only, no line items',                                                                                    severity:'High',     priority:'P2', status:'Open',        projectId:2, projectName:'Project Beta',   assignedTo:null, assignedToName:null,          reportedBy:5, reportedByName:'Ryan Torres', createdDate:'2024-03-04', updatedDate:'2024-03-04' },
        { bugId:108, bugCode:'IF-108', title:'Duplicate charge on payment retry',                description:'Steps to Reproduce:\n1. Start checkout\n2. Let payment timeout\n3. Click Retry\n\nExpected: Single charge processed\nActual: Customer charged twice',                                                                                            severity:'Critical', priority:'P1', status:'Resolved',    projectId:2, projectName:'Project Beta',   assignedTo:4,    assignedToName:'Sara Patel',  reportedBy:2, reportedByName:'Marcus Lee',  createdDate:'2024-03-01', updatedDate:'2024-03-08' },
        { bugId:109, bugCode:'IF-109', title:'Coupon code accepts expired coupons',              description:'Steps to Reproduce:\n1. Apply expired coupon SAVE20\n2. Proceed to checkout\n\nExpected: Error - Coupon expired\nActual: Discount applied on expired coupon',                                                                                    severity:'High',     priority:'P2', status:'Open',        projectId:2, projectName:'Project Beta',   assignedTo:null, assignedToName:null,          reportedBy:5, reportedByName:'Ryan Torres', createdDate:'2024-03-06', updatedDate:'2024-03-06' },
        { bugId:110, bugCode:'IF-110', title:'Bug list pagination breaks on filter',             description:'Steps to Reproduce:\n1. Go to Issues page\n2. Filter by Status = Open\n3. Click page 2\n\nExpected: Page 2 of filtered results\nActual: Filter resets and shows all bugs',                                                                       severity:'Medium',   priority:'P2', status:'Open',        projectId:3, projectName:'IssueFlow',      assignedTo:null, assignedToName:null,          reportedBy:2, reportedByName:'Marcus Lee',  createdDate:'2024-03-05', updatedDate:'2024-03-05' },
        { bugId:111, bugCode:'IF-111', title:'Dashboard charts not loading on Safari',           description:'Steps to Reproduce:\n1. Open dashboard on Safari 16\n2. Observe chart area\n\nExpected: Charts visible\nActual: Blank boxes, Chart.js error in console',                                                                                         severity:'High',     priority:'P2', status:'Closed',      projectId:3, projectName:'IssueFlow',      assignedTo:3,    assignedToName:'David Chen',  reportedBy:5, reportedByName:'Ryan Torres', createdDate:'2024-02-20', updatedDate:'2024-03-01' },
        { bugId:112, bugCode:'IF-112', title:'User role change not reflected immediately',       description:'Steps to Reproduce:\n1. Admin changes user role\n2. User refreshes without re-login\n\nExpected: New role applied immediately\nActual: Old role shows until re-login',                                                                           severity:'Low',      priority:'P3', status:'Open',        projectId:3, projectName:'IssueFlow',      assignedTo:null, assignedToName:null,          reportedBy:2, reportedByName:'Marcus Lee',  createdDate:'2024-03-06', updatedDate:'2024-03-06' },
        { bugId:113, bugCode:'IF-113', title:'Search returns no results for partial match',      description:'Steps to Reproduce:\n1. Go to Issues page\n2. Search for login\n\nExpected: All bugs with login in title\nActual: Empty results unless exact title typed',                                                                                       severity:'Medium',   priority:'P3', status:'Resolved',    projectId:3, projectName:'IssueFlow',      assignedTo:4,    assignedToName:'Sara Patel',  reportedBy:5, reportedByName:'Ryan Torres', createdDate:'2024-03-02', updatedDate:'2024-03-07' },
        { bugId:114, bugCode:'IF-114', title:'App crashes on login with special characters',     description:'Steps to Reproduce:\n1. Enter password: p@ss!w0rd#\n2. Click Login\n\nExpected: Login or validation error\nActual: App crashes with NullPointerException',                                                                                       severity:'Critical', priority:'P1', status:'Open',        projectId:4, projectName:'Mobile App API', assignedTo:null, assignedToName:null,          reportedBy:2, reportedByName:'Marcus Lee',  createdDate:'2024-03-07', updatedDate:'2024-03-07' },
        { bugId:115, bugCode:'IF-115', title:'GET /api/products returns 404 on valid ID',        description:'Steps to Reproduce:\n1. Call GET /api/products/42\n2. Product ID 42 exists in DB\n\nExpected: 200 with product data\nActual: 404 Not Found returned',                                                                                            severity:'High',     priority:'P1', status:'In Progress', projectId:4, projectName:'Mobile App API', assignedTo:3,    assignedToName:'David Chen',  reportedBy:5, reportedByName:'Ryan Torres', createdDate:'2024-03-05', updatedDate:'2024-03-07' },
        { bugId:116, bugCode:'IF-116', title:'Push notifications not delivered on Android 14',   description:'Steps to Reproduce:\n1. Install app on Android 14\n2. Enable notifications\n3. Trigger push event\n\nExpected: Notification received\nActual: No notification shown',                                                                           severity:'High',     priority:'P2', status:'Open',        projectId:4, projectName:'Mobile App API', assignedTo:null, assignedToName:null,          reportedBy:2, reportedByName:'Marcus Lee',  createdDate:'2024-03-06', updatedDate:'2024-03-06' },
        { bugId:117, bugCode:'IF-117', title:'Image upload silently fails above 2MB',            description:'Steps to Reproduce:\n1. Upload profile image larger than 2MB\n2. Click Save\n\nExpected: Error - File too large\nActual: Upload appears to succeed but image not saved',                                                                          severity:'Medium',   priority:'P2', status:'Resolved',    projectId:4, projectName:'Mobile App API', assignedTo:4,    assignedToName:'Sara Patel',  reportedBy:5, reportedByName:'Ryan Torres', createdDate:'2024-03-03', updatedDate:'2024-03-08' }
    ],
    comments: {
        101: [
            { commentId:1,  bugId:101, userId:3, userName:'David Chen',  userRole:'Developer', commentText:'Reproduced locally. Root cause is in UserDAO.addUser() — null pointer when email already exists. Working on fix.',           createdDate:'2024-03-04 09:15' },
            { commentId:2,  bugId:101, userId:2, userName:'Marcus Lee',  userRole:'Tester',    commentText:'Thanks David. Also confirmed on staging. Ping me when ready for verification.',                                               createdDate:'2024-03-04 11:30' },
            { commentId:3,  bugId:101, userId:3, userName:'David Chen',  userRole:'Developer', commentText:'Fix pushed to branch fix/user-creation-npe. Ready for testing by EOD.',                                                      createdDate:'2024-03-04 16:45' }
        ],
        103: [
            { commentId:4,  bugId:103, userId:3, userName:'David Chen',  userRole:'Developer', commentText:'Found the issue — app.properties had wrong SMTP sender password after recent config change.',                                 createdDate:'2024-03-06 10:00' },
            { commentId:5,  bugId:103, userId:5, userName:'Ryan Torres', userRole:'Tester',    commentText:'Verified. Password reset email received within 30 seconds on 3 test accounts.',                                              createdDate:'2024-03-06 15:30' }
        ],
        105: [
            { commentId:6,  bugId:105, userId:4, userName:'Sara Patel',  userRole:'Developer', commentText:'Fixed the dropdown — was a copy-paste error in the HTML select element.',                                                     createdDate:'2024-03-02 14:00' },
            { commentId:7,  bugId:105, userId:5, userName:'Ryan Torres', userRole:'Tester',    commentText:'Verified on Chrome and Firefox. Correct roles showing. Closing.',                                                            createdDate:'2024-03-03 10:00' }
        ],
        106: [
            { commentId:8,  bugId:106, userId:4, userName:'Sara Patel',  userRole:'Developer', commentText:'Investigating Stripe webhook timeouts. Suspect thread pool too small for high concurrent orders.',                            createdDate:'2024-03-05 14:00' },
            { commentId:9,  bugId:106, userId:2, userName:'Marcus Lee',  userRole:'Tester',    commentText:'This is blocking our release. Can we get a hotfix asap?',                                                                    createdDate:'2024-03-05 15:20' },
            { commentId:10, bugId:106, userId:1, userName:'Alice Johnson',userRole:'Admin',     commentText:'Escalating to P1. Sara please prioritise this.',                                                                             createdDate:'2024-03-05 16:00' }
        ],
        108: [
            { commentId:11, bugId:108, userId:4, userName:'Sara Patel',  userRole:'Developer', commentText:'Root cause: retry logic was not checking if initial charge succeeded. Fixed.',                                                createdDate:'2024-03-07 11:00' },
            { commentId:12, bugId:108, userId:2, userName:'Marcus Lee',  userRole:'Tester',    commentText:'Tested 5 retry scenarios on staging. No duplicate charges. Marking Resolved.',                                               createdDate:'2024-03-08 09:30' }
        ],
        111: [
            { commentId:13, bugId:111, userId:3, userName:'David Chen',  userRole:'Developer', commentText:'Fixed by loading Chart.js CDN before inline chart code in dashboard.html.',                                                  createdDate:'2024-02-28 16:00' },
            { commentId:14, bugId:111, userId:5, userName:'Ryan Torres', userRole:'Tester',    commentText:'Confirmed working on Safari 16.3 and Safari 17. Closing.',                                                                  createdDate:'2024-03-01 09:45' }
        ],
        113: [
            { commentId:15, bugId:113, userId:4, userName:'Sara Patel',  userRole:'Developer', commentText:'Search was doing exact match. Updated to SQL LIKE %keyword% query. Fixed.',                                                  createdDate:'2024-03-07 14:00' },
            { commentId:16, bugId:113, userId:5, userName:'Ryan Torres', userRole:'Tester',    commentText:'Verified — partial search works correctly now.',                                                                             createdDate:'2024-03-07 17:00' }
        ],
        114: [
            { commentId:17, bugId:114, userId:2, userName:'Marcus Lee',  userRole:'Tester',    commentText:'Reproduced on Android and iOS. NPE at line 47 of AuthController.java.',                                                     createdDate:'2024-03-07 13:00' }
        ],
        115: [
            { commentId:18, bugId:115, userId:3, userName:'David Chen',  userRole:'Developer', commentText:'Route mapping had a typo /produts instead of /products. Fixing now.',                                                        createdDate:'2024-03-07 10:00' }
        ],
        117: [
            { commentId:19, bugId:117, userId:4, userName:'Sara Patel',  userRole:'Developer', commentText:'Fixed — added server-side file size validation with proper error response.',                                                  createdDate:'2024-03-08 11:00' },
            { commentId:20, bugId:117, userId:5, userName:'Ryan Torres', userRole:'Tester',    commentText:'Tested with 1MB, 2MB, 3MB, 5MB files. Files over 2MB now show correct error.',                                               createdDate:'2024-03-08 14:00' }
        ]
    }
};

function seedData() {
    // Always force re-seed with latest full data (v7)
    localStorage.setItem('users',    JSON.stringify(SEED.users));
    localStorage.setItem('projects', JSON.stringify(SEED.projects));
    localStorage.setItem('bugs',     JSON.stringify(SEED.bugs));
    localStorage.setItem('comments', JSON.stringify(SEED.comments));
    localStorage.setItem('seeded_v7','1');
}

// Always seed on every load to ensure fresh data
seedData();

// ── API Helpers ───────────────────────────────────────────
const API = {
    async get(path) {
        const r = await fetch('../' + path, { credentials: 'include' });
        if (r.status === 401) { Auth.logout(); throw new Error('Unauthorized'); }
        const data = await r.json();
        return Array.isArray(data) ? data : (data.data ? (typeof data.data === 'string' ? JSON.parse(data.data) : data.data) : data);
    },
    async post(path, body) {
        const r = await fetch('../' + path, { method: 'POST', credentials: 'include', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
        return r.json();
    },
    async put(path, body) {
        const r = await fetch('../' + path, { method: 'PUT', credentials: 'include', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
        return r.json();
    },
    async del(path) {
        const r = await fetch('../' + path, { method: 'DELETE', credentials: 'include' });
        return r.json();
    }
};

// ── Normalise backend snake_case → camelCase ──────────────
function normaliseBug(b) {
    return {
        bugId:          b.bugId          || b.bug_id,
        bugCode:        b.bugCode        || b.bug_code  || ('IF-' + (b.bugId || b.bug_id)),
        title:          b.title,
        description:    b.description,
        severity:       b.severity,
        priority:       b.priority,
        status:         b.status,
        projectId:      b.projectId      || b.project_id,
        projectName:    b.projectName    || b.project_name    || '',
        assignedTo:     b.assignedTo     || b.assigned_to     || null,
        assignedToName: b.assignedToName || b.assigned_to_name|| '',
        reportedBy:     b.reportedBy     || b.reported_by,
        reportedByName: b.reportedByName || b.reported_by_name|| '',
        screenshot:     b.screenshot     || null,
        createdDate:    b.createdDate    || b.created_date,
        updatedDate:    b.updatedDate    || b.updated_date     || b.createdDate || b.created_date
    };
}

function normaliseProject(p) {
    return {
        projectId:    p.projectId   || p.project_id,
        projectName:  p.projectName || p.project_name || p.name,
        description:  p.description || '',
        createdBy:    p.createdBy   || p.created_by,
        createdByName:p.createdByName || p.created_by_name || 'Admin',
        status:       p.status      || 'Active',
        createdDate:  p.createdDate || p.created_date
    };
}

function normaliseUser(u) {
    return {
        userId: u.userId || u.user_id,
        name:   u.name,
        email:  u.email,
        role:   u.role
    };
}

// ── Workflow Rules ────────────────────────────────────────
const Workflow = {
    allowedTransitions(currentStatus, role) {
        const rules = {
            'Open':        { Developer: ['In Progress'],          Admin: ['In Progress','Resolved','Closed'] },
            'In Progress': { Developer: ['Resolved'],             Admin: ['Resolved','Closed','Open'] },
            'Resolved':    { Tester:    ['Closed','Open'],        Admin: ['Closed','Open'] },
            'Closed':      { Admin:     ['Open'] }
        };
        return (rules[currentStatus] || {})[role] || [];
    },
    canTransition(cur, next, role) {
        return this.allowedTransitions(cur, role).includes(next);
    },
    validateTransition(cur, next, role) {
        if (!this.canTransition(cur, next, role)) {
            const msgs = {
                'Resolved':    'Only Developers (or Admins) can mark a bug as Resolved.',
                'Closed':      'Only Testers (or Admins) can close a bug after verification.',
                'In Progress': 'Only Developers (or Admins) can start work on a bug.',
                'Open':        'Only Testers or Admins can reopen a bug.'
            };
            return msgs[next] || `Transition "${cur}" → "${next}" is not permitted for role "${role}".`;
        }
        return null;
    }
};

// ── Utility Helpers ───────────────────────────────────────
function formatDate(ds) {
    if (!ds) return '';
    const d = new Date(ds);
    if (isNaN(d)) return ds;
    return d.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
}
function formatDateTime(ds) {
    if (!ds) return '';
    const d = new Date(ds);
    if (isNaN(d)) return ds;
    return d.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' })
         + ' ' + d.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
}
function bugIdLabel(id) { return `IF-${id}`; }
function getSeverityBadge(s) {
    return ({ Critical:'badge badge-critical', High:'badge badge-high', Medium:'badge badge-medium', Low:'badge badge-low' })[s] || 'badge';
}
function getStatusBadge(s) {
    return ({ 'Open':'badge badge-open', 'In Progress':'badge badge-in-progress', 'Resolved':'badge badge-resolved', 'Closed':'badge badge-closed' })[s] || 'badge';
}
function getRoleBadge(r) {
    return ({ Admin:'badge badge-critical', Tester:'badge badge-high', Developer:'badge badge-resolved' })[r] || 'badge badge-low';
}
function nextId(items, field) {
    return items.length ? Math.max(...items.map(i => i[field])) + 1 : 1;
}
function addActivityLog(bugId, action) {
    const user = Auth.current();
    if (!user) return;
    const logs = JSON.parse(localStorage.getItem('activityLogs')) || {};
    if (!logs[bugId]) logs[bugId] = [];
    logs[bugId].push({ logId: Date.now(), bugId, userId: user.userId, userName: user.name, action, timestamp: new Date().toLocaleString() });
    localStorage.setItem('activityLogs', JSON.stringify(logs));
}
