/* =====================================================
   VIBE CAFE ADMIN - ADMIN.JS
===================================================== */

document.addEventListener("DOMContentLoaded", function () {

    initLucide();
    initSidebar();
    initUserDropdown();
    initActiveMenu();
    initBreadcrumb();
    initConfirmActions();

});

/* =====================================================
   1. LUCI​​DE ICONS
===================================================== */

function initLucide() {

    if (window.lucide) {
        lucide.createIcons();
    }

}

/* =====================================================
   2. SIDEBAR
===================================================== */

function initSidebar() {

    const sidebar = document.getElementById("adminSidebar");
    const toggleBtn = document.getElementById("sidebarToggle");
    const overlay = document.getElementById("sidebarOverlay");

    if (!sidebar || !toggleBtn) {
        return;
    }

    toggleBtn.addEventListener("click", function () {

        if (window.innerWidth <= 768) {

            sidebar.classList.toggle("sidebar-open");

            if (overlay) {
                overlay.classList.toggle("overlay-visible");
            }

        } else {

            sidebar.classList.toggle("sidebar-collapsed");

            document.body.classList.toggle(
                "sidebar-collapsed",
                sidebar.classList.contains("sidebar-collapsed")
            );

        }

    });

    if (overlay) {

        overlay.addEventListener("click", function () {

            sidebar.classList.remove("sidebar-open");
            overlay.classList.remove("overlay-visible");

        });

    }

    window.addEventListener("resize", function () {

        if (window.innerWidth > 768) {

            sidebar.classList.remove("sidebar-open");

            if (overlay) {
                overlay.classList.remove("overlay-visible");
            }

        }

    });

}

/* =====================================================
   3. USER DROPDOWN
===================================================== */

function initUserDropdown() {

    const toggleBtn = document.getElementById("userDropdownToggle");
    const dropdown = document.getElementById("userDropdown");
    const userContainer = document.getElementById("navbarUser");

    if (!toggleBtn || !dropdown || !userContainer) {
        return;
    }

    toggleBtn.addEventListener("click", function (event) {

        event.stopPropagation();

        const isOpen = dropdown.classList.toggle("dropdown-open");

        toggleBtn.setAttribute("aria-expanded", isOpen);

    });

    document.addEventListener("click", function (event) {

        if (!userContainer.contains(event.target)) {

            closeUserDropdown(toggleBtn, dropdown);

        }

    });

    document.addEventListener("keydown", function (event) {

        if (event.key === "Escape") {

            closeUserDropdown(toggleBtn, dropdown);

        }

    });

}

function closeUserDropdown(toggleBtn, dropdown) {

    dropdown.classList.remove("dropdown-open");

    toggleBtn.setAttribute("aria-expanded", "false");

}

/* =====================================================
   4. ACTIVE MENU
===================================================== */

function initActiveMenu() {

    const sidebar = document.getElementById("adminSidebar");

    if (!sidebar) {
        return;
    }

    const links = sidebar.querySelectorAll(".sidebar-menu a");

    const currentPath = normalizePath(window.location.pathname);

    links.forEach(function (link) {

        const linkPath = normalizePath(
            new URL(link.href, window.location.origin).pathname
        );

        if (linkPath === currentPath) {

            link.classList.add("active");

            link.setAttribute("aria-current", "page");

        } else {

            link.classList.remove("active");

            link.removeAttribute("aria-current");

        }

    });

}

function normalizePath(path) {

    if (!path) {
        return "/";
    }

    path = path.replace(/\/+$/, "");

    return path || "/";

}

/* =====================================================
   5. BREADCRUMB / PAGE TITLE
===================================================== */

function initBreadcrumb() {

    const pageTitle = document.getElementById("pageTitle");

    if (!pageTitle) {
        return;
    }

    const activeLink = document.querySelector(
        ".sidebar-menu a.active"
    );

    if (activeLink) {

        const menuText = activeLink.querySelector("span");

        if (menuText) {

            pageTitle.textContent = menuText.textContent.trim();

        }

    }

}

/* =====================================================
   6. CONFIRM ACTION
===================================================== */

function initConfirmActions() {

    const confirmElements = document.querySelectorAll(
        "[data-confirm]"
    );

    confirmElements.forEach(function (element) {

        element.addEventListener("click", function (event) {

            const message = element.getAttribute("data-confirm");

            if (message && !window.confirm(message)) {

                event.preventDefault();

            }

        });

    });

}

/* =====================================================
   7. GLOBAL HELPER
===================================================== */

window.VibeAdmin = {

    refreshIcons: function () {

        initLucide();

    },

    closeSidebar: function () {

        const sidebar = document.getElementById("adminSidebar");
        const overlay = document.getElementById("sidebarOverlay");

        if (sidebar) {
            sidebar.classList.remove("sidebar-open");
        }

        if (overlay) {
            overlay.classList.remove("overlay-visible");
        }

    },

    closeDropdown: function () {

        const toggleBtn = document.getElementById(
            "userDropdownToggle"
        );

        const dropdown = document.getElementById(
            "userDropdown"
        );

        if (toggleBtn && dropdown) {

            closeUserDropdown(toggleBtn, dropdown);

        }

    }

};