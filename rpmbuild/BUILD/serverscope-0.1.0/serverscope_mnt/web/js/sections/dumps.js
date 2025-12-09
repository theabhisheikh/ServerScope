// Dumps tab placeholder (Phase 5 will implement actual dump import/export)

(function () {
    function renderDumps(root) {
        root.innerHTML = `
            <div class="ss-card">
                <div class="ss-card-title">Dumps (Coming Soon)</div>
                <p class="text-muted">
                    Customer-wide dumps (including all servers) and offline viewing
                    will be implemented in Phase 5. For now, this section is disabled.
                </p>
            </div>
        `;
    }

    window.ServerScopeDumps = {
        renderDumps
    };
})();
