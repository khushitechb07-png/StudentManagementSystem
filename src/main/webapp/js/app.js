/* ==========================================================================
   Student Management System (SMS) - Client-side JavaScript Helpers
   ========================================================================== */

document.addEventListener('DOMContentLoaded', function () {
    // 1. Mobile Sidebar Drawer Toggle
    const sidebar = document.getElementById('smsSidebar');
    const toggleBtn = document.getElementById('sidebarToggleBtn');
    const backdrop = document.getElementById('sidebarBackdrop');

    function closeSidebar() {
        if (sidebar) sidebar.classList.remove('open');
        if (backdrop) backdrop.classList.remove('show');
    }

    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener('click', function () {
            sidebar.classList.toggle('open');
            if (backdrop) backdrop.classList.toggle('show');
        });
    }

    if (backdrop) {
        backdrop.addEventListener('click', closeSidebar);
    }

    // 2. Password visibility toggle on Login page
    const pwdToggle = document.getElementById('togglePasswordBtn');
    const pwdInput = document.getElementById('password');
    if (pwdToggle && pwdInput) {
        pwdToggle.addEventListener('click', function () {
            const isHidden = pwdInput.getAttribute('type') === 'password';
            pwdInput.setAttribute('type', isHidden ? 'text' : 'password');
            const icon = pwdToggle.querySelector('i');
            if (icon) {
                icon.className = isHidden ? 'bi bi-eye-slash' : 'bi bi-eye';
            }
        });
    }

    // 3. Bootstrap 5 Client-Side Form Validation
    const forms = document.querySelectorAll('.needs-validation');
    Array.prototype.slice.call(forms).forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });

    // 4. Reusable Delete Confirmation Modal (submits POST form safely)
    const deleteModalEl = document.getElementById('deleteConfirmModal');
    if (deleteModalEl) {
        deleteModalEl.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            if (!button) return;

            const actionUrl = button.getAttribute('data-action-url');
            const itemId = button.getAttribute('data-item-id');
            const itemName = button.getAttribute('data-item-name') || 'this record';
            const itemType = button.getAttribute('data-item-type') || 'record';

            const form = document.getElementById('deleteConfirmForm');
            const idInput = document.getElementById('deleteItemId');
            const messageEl = document.getElementById('deleteConfirmMessage');

            if (form && actionUrl) form.setAttribute('action', actionUrl);
            if (idInput && itemId) idInput.value = itemId;
            if (messageEl) {
                messageEl.textContent = 'Are you sure you want to permanently delete ' + itemType + ' "' + itemName + '"? This action cannot be undone.';
            }
        });
    }

    // 5. Auto-dismiss success alert banners after 5 seconds
    const autoDismissAlerts = document.querySelectorAll('.alert-auto-dismiss');
    autoDismissAlerts.forEach(function (alertEl) {
        setTimeout(function () {
            if (window.bootstrap && bootstrap.Alert) {
                const bsAlert = bootstrap.Alert.getOrCreateInstance(alertEl);
                bsAlert.close();
            }
        }, 5000);
    });

    // 6. Display current date badge in the topbar
    const dateEl = document.getElementById('currentDateDisplay');
    if (dateEl) {
        const now = new Date();
        const options = { weekday: 'short', day: '2-digit', month: 'short', year: 'numeric' };
        dateEl.textContent = now.toLocaleDateString('en-US', options);
    }

    // 7. Phone input helper: strip disallowed characters while typing
    document.querySelectorAll('input[data-phone-only="true"]').forEach(function (input) {
        input.addEventListener('input', function () {
            input.value = input.value.replace(/[^0-9+\-\s]/g, '');
        });
    });

    // 8. Uppercase helper for Roll Number / Course Code
    document.querySelectorAll('input[data-uppercase="true"]').forEach(function (input) {
        input.addEventListener('blur', function () {
            input.value = input.value.trim().toUpperCase();
        });
    });
});
