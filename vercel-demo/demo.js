/* Student Management System - Interactive Vercel Demo (Browser Storage) */
(function () {
    'use strict';

    const STORAGE_KEY = 'sms_demo_state_v1';
    const AUTH_KEY = 'sms_demo_auth';

    function daysAgo(n) {
        const d = new Date();
        d.setDate(d.getDate() - n);
        return d.toISOString().slice(0, 10);
    }

    function defaultState() {
        return {
            nextCourseId: 6,
            nextStudentId: 11,
            courses: [
                { id: 1, courseCode: 'BTECH-CS', courseName: 'B.Tech Computer Science', duration: '4 Years', description: 'Undergraduate engineering program covering Java, DBMS, Operating Systems, and Algorithms.' },
                { id: 2, courseCode: 'BTECH-IT', courseName: 'B.Tech Information Technology', duration: '4 Years', description: 'Focuses on web engineering, networking, cloud computing, and enterprise software.' },
                { id: 3, courseCode: 'BCA', courseName: 'Bachelor of Computer Applications', duration: '3 Years', description: 'Practical degree in programming, web development, software engineering, and databases.' },
                { id: 4, courseCode: 'BSC-CS', courseName: 'B.Sc Computer Science', duration: '3 Years', description: 'Core computer science foundations, mathematics, data structures, and programming.' },
                { id: 5, courseCode: 'MCA', courseName: 'Master of Computer Applications', duration: '2 Years', description: 'Postgraduate program in advanced software architecture, AI, and distributed systems.' }
            ],
            students: [
                { id: 1, fullName: 'Aarav Sharma', rollNumber: 'CS2026001', email: 'aarav.sharma@college.edu', phone: '9876543210', gender: 'Male', courseId: 1, address: '14 MG Road, Pune, Maharashtra', registrationDate: daysAgo(2) },
                { id: 2, fullName: 'Priya Patel', rollNumber: 'CS2026002', email: 'priya.patel@college.edu', phone: '9876501234', gender: 'Female', courseId: 1, address: '22 Navrangpura, Ahmedabad, Gujarat', registrationDate: daysAgo(4) },
                { id: 3, fullName: 'Rohan Verma', rollNumber: 'IT2026001', email: 'rohan.verma@college.edu', phone: '9811223344', gender: 'Male', courseId: 2, address: '88 Civil Lines, Jaipur, Rajasthan', registrationDate: daysAgo(6) },
                { id: 4, fullName: 'Ananya Iyer', rollNumber: 'BCA202601', email: 'ananya.iyer@college.edu', phone: '9845011223', gender: 'Female', courseId: 3, address: '19 Indiranagar, Bengaluru, Karnataka', registrationDate: daysAgo(10) },
                { id: 5, fullName: 'Kabir Nair', rollNumber: 'IT2026002', email: 'kabir.nair@college.edu', phone: '9898765432', gender: 'Male', courseId: 2, address: '41 Marine Drive, Kochi, Kerala', registrationDate: daysAgo(18) },
                { id: 6, fullName: 'Sneha Kulkarni', rollNumber: 'BSC202601', email: 'sneha.kulkarni@college.edu', phone: '9765432109', gender: 'Female', courseId: 4, address: '7 FC Road, Pune, Maharashtra', registrationDate: daysAgo(35) },
                { id: 7, fullName: 'Vikram Singh', rollNumber: 'CS2026003', email: 'vikram.singh@college.edu', phone: '9820123456', gender: 'Male', courseId: 1, address: '55 Gomti Nagar, Lucknow, Uttar Pradesh', registrationDate: daysAgo(42) },
                { id: 8, fullName: 'Meera Deshmukh', rollNumber: 'MCA202601', email: 'meera.deshmukh@college.edu', phone: '9712345678', gender: 'Female', courseId: 5, address: '12 Dharampeth, Nagpur, Maharashtra', registrationDate: daysAgo(50) },
                { id: 9, fullName: 'Arjun Reddy', rollNumber: 'BCA202602', email: 'arjun.reddy@college.edu', phone: '9900112233', gender: 'Male', courseId: 3, address: '30 Banjara Hills, Hyderabad, Telangana', registrationDate: daysAgo(65) },
                { id: 10, fullName: 'Diya Chatterjee', rollNumber: 'BSC202602', email: 'diya.chatterjee@college.edu', phone: '9830044556', gender: 'Female', courseId: 4, address: '63 Salt Lake Sector V, Kolkata, West Bengal', registrationDate: daysAgo(80) }
            ]
        };
    }

    function loadState() {
        try {
            const raw = localStorage.getItem(STORAGE_KEY);
            if (!raw) return defaultState();
            const parsed = JSON.parse(raw);
            if (!parsed || !Array.isArray(parsed.students) || !Array.isArray(parsed.courses)) return defaultState();
            return parsed;
        } catch (e) {
            return defaultState();
        }
    }

    let state = loadState();
    let currentView = 'dashboard';
    let currentSearch = { keyword: '', courseId: '' };
    let pendingDelete = null;

    function saveState() {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    }

    function esc(value) {
        return String(value == null ? '' : value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#x27;');
    }

    function initials(name) {
        const parts = String(name || '').trim().split(/\s+/).filter(Boolean);
        if (parts.length === 0) return 'ST';
        if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
        return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
    }

    function getCourse(id) {
        return state.courses.find(c => c.id === Number(id)) || { courseCode: 'N/A', courseName: 'Unknown Course' };
    }

    function flash(type, msg) {
        const el = document.getElementById('flashBanner');
        const icon = type === 'success' ? 'bi-check-circle-fill' : 'bi-exclamation-triangle-fill';
        el.innerHTML = `<div class="alert alert-${type} alert-dismissible fade show d-flex align-items-center gap-2" role="alert">
            <i class="bi ${icon}"></i><span>${esc(msg)}</span>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>`;
        if (type === 'success') {
            setTimeout(() => { el.innerHTML = ''; }, 4500);
        }
    }

    function setHeader(title, subtitle, activeNav) {
        document.getElementById('topbarTitle').textContent = title;
        document.getElementById('topbarSubtitle').textContent = subtitle;
        document.querySelectorAll('.sms-nav-link').forEach(link => {
            link.classList.toggle('active', link.getAttribute('data-nav') === activeNav);
        });
    }

    function closeMobileSidebar() {
        document.getElementById('smsSidebar').classList.remove('open');
        document.getElementById('sidebarBackdrop').classList.remove('show');
    }

    function isLoggedIn() {
        return sessionStorage.getItem(AUTH_KEY) === '1';
    }

    function showLogin(alertHtml) {
        document.getElementById('appShell').classList.add('d-none');
        document.getElementById('loginView').classList.remove('d-none');
        document.getElementById('loginAlert').innerHTML = alertHtml || '';
    }

    function showApp() {
        document.getElementById('loginView').classList.add('d-none');
        document.getElementById('appShell').classList.remove('d-none');
        navigate('dashboard');
    }

    function navigate(view, param) {
        closeMobileSidebar();
        currentView = view;
        document.getElementById('flashBanner').innerHTML = '';
        if (view === 'dashboard') renderDashboard();
        else if (view === 'students') renderStudents();
        else if (view === 'add-student') renderStudentForm(null);
        else if (view === 'edit-student') renderStudentForm(state.students.find(s => s.id === Number(param)) || null);
        else if (view === 'student-details') renderStudentDetails(Number(param));
        else if (view === 'courses') renderCourses();
        else if (view === 'add-course') renderCourseForm(null);
        else if (view === 'edit-course') renderCourseForm(state.courses.find(c => c.id === Number(param)) || null);
        window.scrollTo({ top: 0, behavior: 'instant' });
    }

    function renderDashboard() {
        setHeader('Dashboard', 'Overview of students, courses, and registrations', 'dashboard');
        const total = state.students.length;
        const male = state.students.filter(s => s.gender === 'Male').length;
        const female = state.students.filter(s => s.gender === 'Female').length;
        const other = state.students.filter(s => s.gender === 'Other').length;
        const ym = new Date().toISOString().slice(0, 7);
        const thisMonth = state.students.filter(s => String(s.registrationDate).startsWith(ym)).length;

        const recent = [...state.students].sort((a, b) => (b.registrationDate.localeCompare(a.registrationDate) || b.id - a.id)).slice(0, 6);
        const courseStats = state.courses.map(c => ({
            label: `${c.courseCode} - ${c.courseName}`,
            count: state.students.filter(s => s.courseId === c.id).length
        })).sort((a, b) => b.count - a.count);

        const recentRows = recent.length ? recent.map(s => {
            const c = getCourse(s.courseId);
            return `<tr>
                <td><div class="d-flex align-items-center gap-2">
                    <span class="sms-avatar">${esc(initials(s.fullName))}</span>
                    <div><div class="fw-semibold">${esc(s.fullName)}</div><div class="text-muted small">${esc(s.email)}</div></div>
                </div></td>
                <td><span class="badge-roll">${esc(s.rollNumber)}</span></td>
                <td><span class="badge-course">${esc(c.courseCode)}</span></td>
                <td class="text-muted small">${esc(s.registrationDate)}</td>
                <td class="text-end"><button type="button" class="btn btn-sm btn-outline-primary btn-action" data-view-student="${s.id}" title="View"><i class="bi bi-eye"></i></button></td>
            </tr>`;
        }).join('') : '';

        const statsBars = courseStats.map(item => {
            const pct = total > 0 ? Math.round((item.count * 100) / total) : 0;
            return `<div class="mb-3">
                <div class="d-flex justify-content-between small mb-1">
                    <span class="fw-semibold text-truncate pe-2">${esc(item.label)}</span>
                    <span class="text-primary fw-bold">${item.count}</span>
                </div>
                <div class="sms-progress"><div class="sms-progress-bar" style="width:${pct}%"></div></div>
            </div>`;
        }).join('');

        const genderRows = [['Male', male], ['Female', female], ['Other', other]].map(([g, n]) => {
            const pct = total > 0 ? Math.round((n * 100) / total) : 0;
            return `<div class="d-flex align-items-center justify-content-between py-2 border-bottom">
                <span class="fw-medium">${g}</span>
                <div class="d-flex align-items-center gap-2">
                    <span class="fw-bold">${n}</span>
                    <span class="badge bg-light text-secondary border" style="min-width:48px;">${pct}%</span>
                </div>
            </div>`;
        }).join('');

        document.getElementById('viewContainer').innerHTML = `
            <div class="sms-hero-banner mb-4">
                <div class="row align-items-center g-3 position-relative" style="z-index:1;">
                    <div class="col-md-8">
                        <h3 class="fw-bold mb-1">Welcome back, System Administrator!</h3>
                        <p class="mb-0">Live student and course statistics calculated directly from your records.</p>
                    </div>
                    <div class="col-md-4 text-md-end">
                        <button type="button" class="btn btn-light text-primary fw-bold shadow-sm" data-nav="add-student">
                            <i class="bi bi-person-plus-fill me-1"></i> Add New Student
                        </button>
                    </div>
                </div>
            </div>

            <div class="row g-3 mb-4">
                <div class="col-sm-6 col-xl-3"><div class="sms-stat-card"><div><div class="sms-stat-label">Total Students</div><div class="sms-stat-value">${total}</div><div class="sms-stat-note"><i class="bi bi-database-check text-primary me-1"></i>Active records</div></div><div class="sms-stat-icon icon-blue"><i class="bi bi-people-fill"></i></div></div></div>
                <div class="col-sm-6 col-xl-3"><div class="sms-stat-card"><div><div class="sms-stat-label">Total Courses</div><div class="sms-stat-value">${state.courses.length}</div><div class="sms-stat-note"><i class="bi bi-mortarboard text-primary me-1"></i>Active programs</div></div><div class="sms-stat-icon icon-indigo"><i class="bi bi-journal-bookmark-fill"></i></div></div></div>
                <div class="col-sm-6 col-xl-3"><div class="sms-stat-card"><div><div class="sms-stat-label">Male / Female</div><div class="sms-stat-value fs-3">${male} / ${female}</div><div class="sms-stat-note">Other: ${other}</div></div><div class="sms-stat-icon icon-cyan"><i class="bi bi-pie-chart-fill"></i></div></div></div>
                <div class="col-sm-6 col-xl-3"><div class="sms-stat-card"><div><div class="sms-stat-label">This Month</div><div class="sms-stat-value">${thisMonth}</div><div class="sms-stat-note"><i class="bi bi-calendar-check text-success me-1"></i>New registrations</div></div><div class="sms-stat-icon icon-emerald"><i class="bi bi-person-check-fill"></i></div></div></div>
            </div>

            <div class="sms-card mb-4">
                <div class="sms-card-header"><h5 class="sms-card-title"><i class="bi bi-lightning-charge-fill text-primary"></i>Quick Actions</h5></div>
                <div class="sms-card-body"><div class="row g-3">
                    <div class="col-sm-6 col-lg-3"><a href="#add-student" class="sms-quick-btn" data-nav="add-student"><i class="bi bi-person-plus-fill"></i><span>Add Student</span></a></div>
                    <div class="col-sm-6 col-lg-3"><a href="#students" class="sms-quick-btn" data-nav="students"><i class="bi bi-search"></i><span>Search Students</span></a></div>
                    <div class="col-sm-6 col-lg-3"><a href="#add-course" class="sms-quick-btn" data-nav="add-course"><i class="bi bi-plus-square-fill"></i><span>Add Course</span></a></div>
                    <div class="col-sm-6 col-lg-3"><a href="#courses" class="sms-quick-btn" data-nav="courses"><i class="bi bi-journal-text"></i><span>View Courses</span></a></div>
                </div></div>
            </div>

            <div class="row g-4">
                <div class="col-xl-8">
                    <div class="sms-card h-100">
                        <div class="sms-card-header">
                            <h5 class="sms-card-title"><i class="bi bi-clock-history text-primary"></i>Recently Registered Students</h5>
                            <button type="button" class="btn btn-sm btn-outline-primary" data-nav="students">View All <i class="bi bi-arrow-right ms-1"></i></button>
                        </div>
                        <div class="table-responsive">
                            ${recent.length ? `<table class="table sms-table align-middle"><thead><tr><th>Student</th><th>Roll No</th><th>Course</th><th>Registered</th><th class="text-end">Action</th></tr></thead><tbody>${recentRows}</tbody></table>`
                            : `<div class="sms-empty-state"><i class="bi bi-people"></i><h6 class="fw-bold">No students yet</h6></div>`}
                        </div>
                    </div>
                </div>
                <div class="col-xl-4">
                    <div class="sms-card h-100">
                        <div class="sms-card-header"><h5 class="sms-card-title"><i class="bi bi-bar-chart-fill text-primary"></i>Student Statistics</h5></div>
                        <div class="sms-card-body">
                            <h6 class="small fw-bold text-uppercase text-muted mb-3">Enrollment by Course</h6>
                            ${statsBars || '<p class="text-muted small">No courses yet.</p>'}
                            <hr class="my-4">
                            <h6 class="small fw-bold text-uppercase text-muted mb-3">Gender Breakdown</h6>
                            ${genderRows}
                        </div>
                    </div>
                </div>
            </div>`;
        bindDynamicEvents();
    }

    function renderStudents() {
        setHeader('Student Directory', 'View, search, edit, and manage all student records', 'students');
        const kw = currentSearch.keyword.trim().toLowerCase();
        const cid = currentSearch.courseId;
        const list = state.students.filter(s => {
            const matchKw = !kw || s.fullName.toLowerCase().includes(kw) || s.rollNumber.toLowerCase().includes(kw);
            const matchCourse = !cid || s.courseId === Number(cid);
            return matchKw && matchCourse;
        }).sort((a, b) => b.id - a.id);

        const courseOpts = state.courses.map(c => `<option value="${c.id}" ${Number(cid) === c.id ? 'selected' : ''}>${esc(c.courseCode)} - ${esc(c.courseName)}</option>`).join('');
        const rows = list.map(s => {
            const c = getCourse(s.courseId);
            const gBadge = s.gender === 'Male' ? 'badge-male' : s.gender === 'Female' ? 'badge-female' : 'badge-other';
            return `<tr>
                <td class="text-muted fw-semibold">#${s.id}</td>
                <td><div class="d-flex align-items-center gap-2"><span class="sms-avatar">${esc(initials(s.fullName))}</span><div><div class="fw-semibold">${esc(s.fullName)}</div><div class="text-muted small">${esc(s.email)}</div></div></div></td>
                <td><span class="badge-roll">${esc(s.rollNumber)}</span></td>
                <td>${esc(s.phone)}</td>
                <td><span class="badge rounded-pill ${gBadge} px-3 py-1">${esc(s.gender)}</span></td>
                <td><span class="badge-course" title="${esc(c.courseName)}">${esc(c.courseCode)}</span></td>
                <td class="text-muted small text-nowrap">${esc(s.registrationDate)}</td>
                <td class="text-end text-nowrap">
                    <button type="button" class="btn btn-sm btn-outline-primary btn-action" data-view-student="${s.id}" title="View"><i class="bi bi-eye"></i></button>
                    <button type="button" class="btn btn-sm btn-outline-warning btn-action" data-edit-student="${s.id}" title="Edit"><i class="bi bi-pencil-square"></i></button>
                    <button type="button" class="btn btn-sm btn-outline-danger btn-action" data-del-student="${s.id}" title="Delete"><i class="bi bi-trash3"></i></button>
                </td>
            </tr>`;
        }).join('');

        document.getElementById('viewContainer').innerHTML = `
            <div class="sms-card mb-4"><div class="sms-card-body">
                <form id="searchForm" class="row g-3 align-items-end">
                    <div class="col-md-5"><label class="form-label">Search by Name or Roll Number</label><div class="input-group"><span class="input-group-text"><i class="bi bi-search"></i></span><input type="text" class="form-control" id="searchKw" value="${esc(currentSearch.keyword)}" placeholder="Enter student name or roll no..."></div></div>
                    <div class="col-md-3"><label class="form-label">Filter by Course</label><select class="form-select" id="searchCourse"><option value="">All Courses</option>${courseOpts}</select></div>
                    <div class="col-md-4 d-flex gap-2">
                        <button type="submit" class="btn btn-primary"><i class="bi bi-search me-1"></i>Search</button>
                        <button type="button" id="clearSearchBtn" class="btn btn-light border"><i class="bi bi-x-lg me-1"></i>Clear</button>
                        <button type="button" class="btn btn-success ms-auto" data-nav="add-student"><i class="bi bi-person-plus-fill me-1"></i>Add</button>
                    </div>
                </form>
            </div></div>

            <div class="sms-card">
                <div class="sms-card-header">
                    <h5 class="sms-card-title"><i class="bi bi-people-fill text-primary"></i>All Students <span class="badge bg-primary-subtle text-primary ms-1">${list.length} found</span></h5>
                    <button type="button" class="btn btn-sm btn-primary" data-nav="add-student"><i class="bi bi-person-plus me-1"></i>Add New Student</button>
                </div>
                <div class="table-responsive">
                    ${list.length ? `<table class="table sms-table align-middle"><thead><tr><th>ID</th><th>Student</th><th>Roll Number</th><th>Phone</th><th>Gender</th><th>Course</th><th>Registered</th><th class="text-end">Actions</th></tr></thead><tbody>${rows}</tbody></table>`
                    : `<div class="sms-empty-state"><i class="bi bi-search"></i><h6 class="fw-bold">No matching students found</h6><p class="small mb-3">Try clearing your search filters.</p></div>`}
                </div>
            </div>`;

        document.getElementById('searchForm').addEventListener('submit', e => {
            e.preventDefault();
            currentSearch.keyword = document.getElementById('searchKw').value;
            currentSearch.courseId = document.getElementById('searchCourse').value;
            renderStudents();
        });
        document.getElementById('clearSearchBtn').addEventListener('click', () => {
            currentSearch = { keyword: '', courseId: '' };
            renderStudents();
        });
        bindDynamicEvents();
    }

    function renderStudentForm(student) {
        const isEdit = !!student;
        setHeader(isEdit ? 'Edit Student' : 'Add New Student', isEdit ? 'Update student personal and academic details' : 'Register a new student in the system', isEdit ? 'students' : 'add-student');
        const today = new Date().toISOString().slice(0, 10);
        const s = student || { fullName: '', rollNumber: '', email: '', phone: '', gender: '', courseId: '', address: '', registrationDate: today };
        const courseOpts = state.courses.map(c => `<option value="${c.id}" ${Number(s.courseId) === c.id ? 'selected' : ''}>${esc(c.courseCode)} - ${esc(c.courseName)}</option>`).join('');

        document.getElementById('viewContainer').innerHTML = `
            <div class="row justify-content-center"><div class="col-xl-10">
                <div class="mb-3"><button type="button" class="btn btn-sm btn-outline-secondary" data-nav="students"><i class="bi bi-arrow-left me-1"></i>Back to Students</button></div>
                <div class="sms-card">
                    <div class="sms-card-header"><h5 class="sms-card-title"><i class="bi ${isEdit ? 'bi-pencil-square' : 'bi-person-plus-fill'} text-primary"></i>${isEdit ? `Edit Student #${s.id}` : 'Student Registration Form'}</h5><span class="badge bg-primary-subtle text-primary">Fields marked * are required</span></div>
                    <div class="sms-card-body">
                        <div id="formErr"></div>
                        <form id="studentForm" class="needs-validation" novalidate>
                            <div class="row g-3">
                                <div class="col-md-6"><label class="form-label">Full Name *</label><input type="text" class="form-control" id="sFullName" value="${esc(s.fullName)}" required minlength="2" maxlength="100"><div class="invalid-feedback">Full name is required.</div></div>
                                <div class="col-md-6"><label class="form-label">Roll Number *</label><input type="text" class="form-control" id="sRoll" pattern="[A-Za-z0-9_-]{3,20}" value="${esc(s.rollNumber)}" required maxlength="20"><div class="invalid-feedback">3–20 alphanumeric chars, hyphens, or underscores.</div></div>
                                <div class="col-md-6"><label class="form-label">Email Address *</label><input type="email" class="form-control" id="sEmail" value="${esc(s.email)}" required maxlength="100"><div class="invalid-feedback">Valid email required.</div></div>
                                <div class="col-md-6"><label class="form-label">Phone Number *</label><input type="tel" class="form-control" id="sPhone" pattern="\\+?[0-9\\s\\-]{10,16}" value="${esc(s.phone)}" required maxlength="16"><div class="invalid-feedback">Valid 10–15 digit phone required.</div></div>
                                <div class="col-md-4"><label class="form-label">Gender *</label><select class="form-select" id="sGender" required><option value="">-- Select Gender --</option><option ${s.gender === 'Male' ? 'selected' : ''}>Male</option><option ${s.gender === 'Female' ? 'selected' : ''}>Female</option><option ${s.gender === 'Other' ? 'selected' : ''}>Other</option></select><div class="invalid-feedback">Select gender.</div></div>
                                <div class="col-md-4"><label class="form-label">Course *</label><select class="form-select" id="sCourse" required><option value="">-- Select Course --</option>${courseOpts}</select><div class="invalid-feedback">Select course.</div></div>
                                <div class="col-md-4"><label class="form-label">Registration Date *</label><input type="date" class="form-control" id="sDate" value="${esc(s.registrationDate)}" required></div>
                                <div class="col-12"><label class="form-label">Address *</label><textarea class="form-control" id="sAddress" rows="3" required minlength="5" maxlength="255">${esc(s.address)}</textarea><div class="invalid-feedback">Address (min 5 characters) required.</div></div>
                            </div>
                            <hr class="my-4">
                            <div class="d-flex justify-content-end gap-2">
                                <button type="button" class="btn btn-light border" data-nav="students">Cancel</button>
                                <button type="submit" class="btn btn-primary px-4"><i class="bi bi-check2-circle me-1"></i>${isEdit ? 'Update Student' : 'Save Student'}</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div></div>`;

        document.getElementById('studentForm').addEventListener('submit', e => {
            e.preventDefault();
            const form = e.target;
            if (!form.checkValidity()) { form.classList.add('was-validated'); return; }
            const data = {
                fullName: document.getElementById('sFullName').value.trim(),
                rollNumber: document.getElementById('sRoll').value.trim().toUpperCase(),
                email: document.getElementById('sEmail').value.trim().toLowerCase(),
                phone: document.getElementById('sPhone').value.trim().replace(/[\s-]/g, ''),
                gender: document.getElementById('sGender').value,
                courseId: Number(document.getElementById('sCourse').value),
                registrationDate: document.getElementById('sDate').value,
                address: document.getElementById('sAddress').value.trim()
            };
            const excludeId = isEdit ? s.id : 0;
            if (state.students.some(x => x.rollNumber === data.rollNumber && x.id !== excludeId)) {
                document.getElementById('formErr').innerHTML = `<div class="alert alert-danger">Roll Number "${esc(data.rollNumber)}" is already assigned to another student.</div>`;
                return;
            }
            if (state.students.some(x => x.email === data.email && x.id !== excludeId)) {
                document.getElementById('formErr').innerHTML = `<div class="alert alert-danger">Email "${esc(data.email)}" is already registered.</div>`;
                return;
            }
            if (isEdit) {
                Object.assign(student, data);
                saveState();
                navigate('student-details', student.id);
                flash('success', `Student "${data.fullName}" updated successfully.`);
            } else {
                const newStu = { id: state.nextStudentId++, ...data };
                state.students.push(newStu);
                saveState();
                navigate('students');
                flash('success', `Student "${data.fullName}" (${data.rollNumber}) added successfully.`);
            }
        });
        bindDynamicEvents();
    }

    function renderStudentDetails(id) {
        const s = state.students.find(x => x.id === id);
        if (!s) { navigate('students'); return; }
        const c = getCourse(s.courseId);
        setHeader('Student Details', 'Complete profile and enrollment information', 'students');
        document.getElementById('viewContainer').innerHTML = `
            <div class="row justify-content-center"><div class="col-xl-10">
                <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2 no-print">
                    <button type="button" class="btn btn-sm btn-outline-secondary" data-nav="students"><i class="bi bi-arrow-left me-1"></i>Back to Directory</button>
                    <div class="d-flex gap-2">
                        <button type="button" onclick="window.print()" class="btn btn-sm btn-outline-primary"><i class="bi bi-printer me-1"></i>Print Profile</button>
                        <button type="button" class="btn btn-sm btn-warning" data-edit-student="${s.id}"><i class="bi bi-pencil-square me-1"></i>Edit</button>
                        <button type="button" class="btn btn-sm btn-danger" data-del-student="${s.id}"><i class="bi bi-trash3 me-1"></i>Delete</button>
                    </div>
                </div>
                <div class="sms-card">
                    <div class="sms-profile-banner"><div class="d-flex align-items-center gap-4 flex-wrap">
                        <div class="sms-avatar sms-avatar-lg bg-white text-primary border-white shadow-sm">${esc(initials(s.fullName))}</div>
                        <div>
                            <div class="d-flex align-items-center gap-2 flex-wrap mb-1"><h3 class="fw-bold mb-0">${esc(s.fullName)}</h3><span class="badge bg-light text-primary fw-bold px-3 py-1">${esc(s.rollNumber)}</span></div>
                            <div class="text-white-50 mb-1"><i class="bi bi-mortarboard-fill me-1"></i>${esc(c.courseCode)} &mdash; ${esc(c.courseName)}</div>
                            <div class="small text-white-50"><i class="bi bi-envelope-fill me-1"></i>${esc(s.email)}</div>
                        </div>
                    </div></div>
                    <div class="sms-card-body"><div class="row g-3">
                        <div class="col-md-4"><div class="sms-detail-item"><div class="sms-detail-label">Student ID</div><div class="sms-detail-value">#${s.id}</div></div></div>
                        <div class="col-md-4"><div class="sms-detail-item"><div class="sms-detail-label">Roll Number</div><div class="sms-detail-value text-primary">${esc(s.rollNumber)}</div></div></div>
                        <div class="col-md-4"><div class="sms-detail-item"><div class="sms-detail-label">Registration Date</div><div class="sms-detail-value">${esc(s.registrationDate)}</div></div></div>
                        <div class="col-md-6"><div class="sms-detail-item"><div class="sms-detail-label">Full Name</div><div class="sms-detail-value">${esc(s.fullName)}</div></div></div>
                        <div class="col-md-6"><div class="sms-detail-item"><div class="sms-detail-label">Gender</div><div class="sms-detail-value">${esc(s.gender)}</div></div></div>
                        <div class="col-md-6"><div class="sms-detail-item"><div class="sms-detail-label">Email Address</div><div class="sms-detail-value">${esc(s.email)}</div></div></div>
                        <div class="col-md-6"><div class="sms-detail-item"><div class="sms-detail-label">Phone Number</div><div class="sms-detail-value">${esc(s.phone)}</div></div></div>
                        <div class="col-md-6"><div class="sms-detail-item"><div class="sms-detail-label">Enrolled Course</div><div class="sms-detail-value">${esc(c.courseCode)} &mdash; ${esc(c.courseName)}</div></div></div>
                        <div class="col-md-6"><div class="sms-detail-item"><div class="sms-detail-label">Residential Address</div><div class="sms-detail-value">${esc(s.address)}</div></div></div>
                    </div></div>
                </div>
            </div></div>`;
        bindDynamicEvents();
    }

    function renderCourses() {
        setHeader('Course Management', 'Create, update, and manage academic courses', 'courses');
        const rows = [...state.courses].sort((a, b) => a.courseName.localeCompare(b.courseName)).map(c => {
            const count = state.students.filter(s => s.courseId === c.id).length;
            return `<tr>
                <td class="text-muted fw-semibold">#${c.id}</td>
                <td><span class="badge-roll">${esc(c.courseCode)}</span></td>
                <td class="fw-semibold">${esc(c.courseName)}</td>
                <td class="text-nowrap"><i class="bi bi-clock text-primary me-1"></i>${esc(c.duration)}</td>
                <td><a href="#students" class="badge-course text-decoration-none" data-filter-course="${c.id}">${count} student(s)</a></td>
                <td class="text-muted small" style="max-width:260px;">${esc(c.description || 'No description')}</td>
                <td class="text-end text-nowrap">
                    <button type="button" class="btn btn-sm btn-outline-warning btn-action" data-edit-course="${c.id}" title="Edit"><i class="bi bi-pencil-square"></i></button>
                    <button type="button" class="btn btn-sm btn-outline-danger btn-action" data-del-course="${c.id}" title="Delete"><i class="bi bi-trash3"></i></button>
                </td>
            </tr>`;
        }).join('');

        document.getElementById('viewContainer').innerHTML = `
            <div class="sms-card">
                <div class="sms-card-header">
                    <h5 class="sms-card-title"><i class="bi bi-journal-bookmark-fill text-primary"></i>Available Courses <span class="badge bg-primary-subtle text-primary ms-1">${state.courses.length} total</span></h5>
                    <button type="button" class="btn btn-sm btn-primary" data-nav="add-course"><i class="bi bi-plus-lg me-1"></i>Add New Course</button>
                </div>
                <div class="table-responsive">
                    ${state.courses.length ? `<table class="table sms-table align-middle"><thead><tr><th>ID</th><th>Course Code</th><th>Course Name</th><th>Duration</th><th>Enrolled Students</th><th>Description</th><th class="text-end">Actions</th></tr></thead><tbody>${rows}</tbody></table>`
                    : `<div class="sms-empty-state"><i class="bi bi-journal-x"></i><h6 class="fw-bold">No courses available</h6></div>`}
                </div>
            </div>`;
        bindDynamicEvents();
    }

    function renderCourseForm(course) {
        const isEdit = !!course;
        setHeader(isEdit ? 'Edit Course' : 'Add New Course', isEdit ? 'Update course information and duration' : 'Create a new academic program', isEdit ? 'courses' : 'add-course');
        const c = course || { courseCode: '', courseName: '', duration: '', description: '' };

        document.getElementById('viewContainer').innerHTML = `
            <div class="row justify-content-center"><div class="col-lg-8">
                <div class="mb-3"><button type="button" class="btn btn-sm btn-outline-secondary" data-nav="courses"><i class="bi bi-arrow-left me-1"></i>Back to Courses</button></div>
                <div class="sms-card">
                    <div class="sms-card-header"><h5 class="sms-card-title"><i class="bi ${isEdit ? 'bi-pencil-square' : 'bi-plus-square-fill'} text-primary"></i>${isEdit ? 'Edit Course Details' : 'Course Creation Form'}</h5><span class="badge bg-primary-subtle text-primary">Fields marked * are required</span></div>
                    <div class="sms-card-body">
                        <div id="courseErr"></div>
                        <form id="courseForm" class="needs-validation" novalidate>
                            <div class="row g-3">
                                <div class="col-md-6"><label class="form-label">Course Code *</label><input type="text" class="form-control" id="cCode" pattern="[A-Za-z0-9_-]{2,20}" value="${esc(c.courseCode)}" required maxlength="20"></div>
                                <div class="col-md-6"><label class="form-label">Duration *</label><input type="text" class="form-control" id="cDuration" value="${esc(c.duration)}" required maxlength="40"></div>
                                <div class="col-12"><label class="form-label">Course Name *</label><input type="text" class="form-control" id="cName" value="${esc(c.courseName)}" required minlength="2" maxlength="100"></div>
                                <div class="col-12"><label class="form-label">Description (Optional)</label><textarea class="form-control" id="cDesc" rows="4" maxlength="300">${esc(c.description || '')}</textarea></div>
                            </div>
                            <hr class="my-4">
                            <div class="d-flex justify-content-end gap-2">
                                <button type="button" class="btn btn-light border" data-nav="courses">Cancel</button>
                                <button type="submit" class="btn btn-primary px-4"><i class="bi bi-check2-circle me-1"></i>${isEdit ? 'Update Course' : 'Save Course'}</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div></div>`;

        document.getElementById('courseForm').addEventListener('submit', e => {
            e.preventDefault();
            const form = e.target;
            if (!form.checkValidity()) { form.classList.add('was-validated'); return; }
            const data = {
                courseCode: document.getElementById('cCode').value.trim().toUpperCase(),
                courseName: document.getElementById('cName').value.trim(),
                duration: document.getElementById('cDuration').value.trim(),
                description: document.getElementById('cDesc').value.trim()
            };
            const excludeId = isEdit ? c.id : 0;
            if (state.courses.some(x => x.courseCode === data.courseCode && x.id !== excludeId)) {
                document.getElementById('courseErr').innerHTML = `<div class="alert alert-danger">Course Code "${esc(data.courseCode)}" already exists.</div>`;
                return;
            }
            if (isEdit) {
                Object.assign(course, data);
                saveState();
                navigate('courses');
                flash('success', `Course "${data.courseName}" updated successfully.`);
            } else {
                state.courses.push({ id: state.nextCourseId++, ...data });
                saveState();
                navigate('courses');
                flash('success', `Course "${data.courseName}" (${data.courseCode}) added successfully.`);
            }
        });
        bindDynamicEvents();
    }

    function openDeleteModal(type, id, name) {
        pendingDelete = { type, id };
        document.getElementById('deleteConfirmMessage').textContent = `Are you sure you want to permanently delete ${type} "${name}"? This action cannot be undone.`;
        bootstrap.Modal.getOrCreateInstance(document.getElementById('deleteConfirmModal')).show();
    }

    function bindDynamicEvents() {
        document.querySelectorAll('[data-nav]').forEach(el => {
            el.onclick = e => { e.preventDefault(); navigate(el.getAttribute('data-nav')); };
        });
        document.querySelectorAll('[data-view-student]').forEach(el => {
            el.onclick = () => navigate('student-details', el.getAttribute('data-view-student'));
        });
        document.querySelectorAll('[data-edit-student]').forEach(el => {
            el.onclick = () => navigate('edit-student', el.getAttribute('data-edit-student'));
        });
        document.querySelectorAll('[data-del-student]').forEach(el => {
            el.onclick = () => {
                const s = state.students.find(x => x.id === Number(el.getAttribute('data-del-student')));
                if (s) openDeleteModal('student', s.id, `${s.fullName} (${s.rollNumber})`);
            };
        });
        document.querySelectorAll('[data-edit-course]').forEach(el => {
            el.onclick = () => navigate('edit-course', el.getAttribute('data-edit-course'));
        });
        document.querySelectorAll('[data-del-course]').forEach(el => {
            el.onclick = () => {
                const c = state.courses.find(x => x.id === Number(el.getAttribute('data-del-course')));
                if (c) openDeleteModal('course', c.id, `${c.courseCode} - ${c.courseName}`);
            };
        });
        document.querySelectorAll('[data-filter-course]').forEach(el => {
            el.onclick = e => {
                e.preventDefault();
                currentSearch = { keyword: '', courseId: el.getAttribute('data-filter-course') };
                navigate('students');
            };
        });
    }

    document.addEventListener('DOMContentLoaded', () => {
        const dateEl = document.getElementById('currentDateDisplay');
        if (dateEl) dateEl.textContent = new Date().toLocaleDateString('en-US', { weekday: 'short', day: '2-digit', month: 'short', year: 'numeric' });

        document.getElementById('sidebarToggleBtn').addEventListener('click', () => {
            document.getElementById('smsSidebar').classList.toggle('open');
            document.getElementById('sidebarBackdrop').classList.toggle('show');
        });
        document.getElementById('sidebarBackdrop').addEventListener('click', closeMobileSidebar);

        document.getElementById('togglePwdBtn').addEventListener('click', () => {
            const input = document.getElementById('loginPassword');
            const isHidden = input.type === 'password';
            input.type = isHidden ? 'text' : 'password';
            document.querySelector('#togglePwdBtn i').className = isHidden ? 'bi bi-eye-slash' : 'bi bi-eye';
        });

        document.getElementById('loginForm').addEventListener('submit', e => {
            e.preventDefault();
            const form = e.target;
            if (!form.checkValidity()) { form.classList.add('was-validated'); return; }
            const u = document.getElementById('loginUsername').value.trim();
            const p = document.getElementById('loginPassword').value;
            if (u === 'admin' && p === 'admin123') {
                sessionStorage.setItem(AUTH_KEY, '1');
                showApp();
            } else {
                document.getElementById('loginAlert').innerHTML = `<div class="alert alert-danger d-flex align-items-center gap-2 py-2"><i class="bi bi-exclamation-circle-fill"></i><span>Invalid username or password. Use admin / admin123.</span></div>`;
            }
        });

        function logout() {
            sessionStorage.removeItem(AUTH_KEY);
            showLogin(`<div class="alert alert-success d-flex align-items-center gap-2 py-2"><i class="bi bi-check-circle-fill"></i><span>You have been signed out successfully.</span></div>`);
        }
        document.getElementById('sidebarLogoutBtn').addEventListener('click', logout);
        document.getElementById('topbarLogoutBtn').addEventListener('click', logout);

        document.getElementById('resetDemoBtn').addEventListener('click', () => {
            state = defaultState();
            saveState();
            navigate(currentView);
            flash('success', 'Sample data restored to defaults.');
        });

        document.getElementById('confirmDeleteBtn').addEventListener('click', () => {
            bootstrap.Modal.getInstance(document.getElementById('deleteConfirmModal')).hide();
            if (!pendingDelete) return;
            if (pendingDelete.type === 'student') {
                const s = state.students.find(x => x.id === pendingDelete.id);
                state.students = state.students.filter(x => x.id !== pendingDelete.id);
                saveState();
                navigate('students');
                if (s) flash('success', `Student "${s.fullName}" deleted successfully.`);
            } else if (pendingDelete.type === 'course') {
                const c = state.courses.find(x => x.id === pendingDelete.id);
                const enrolled = state.students.filter(s => s.courseId === pendingDelete.id).length;
                if (enrolled > 0) {
                    flash('danger', `Cannot delete "${c.courseName}" because ${enrolled} student(s) are currently enrolled in it.`);
                } else {
                    state.courses = state.courses.filter(x => x.id !== pendingDelete.id);
                    saveState();
                    navigate('courses');
                    if (c) flash('success', `Course "${c.courseName}" deleted successfully.`);
                }
            }
            pendingDelete = null;
        });

        if (isLoggedIn()) showApp();
        else showLogin();
    });
})();
