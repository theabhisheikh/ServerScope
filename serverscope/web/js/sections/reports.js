// Reports tab placeholder (Phase 6 will implement actual CSV/XLSX/HTML generation)

(function () {
    function renderReports(root) {
        root.innerHTML = `
            <div class="ss-card">
                <div class="ss-card-title">Reports (Coming Soon)</div>
                <p class="text-muted">
                    Report generation (CSV / XLSX / HTML) with colorful layouts and logging
                    will be implemented in Phase 6.
                </p>
            </div>
        `;
    }

    window.ServerScopeReports = {
        renderReports
    };
})();
