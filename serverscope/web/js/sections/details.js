// Details tab: System Specs, Packages, Dependencies, Storage

(function () {
    const state = window.ServerScopeState;

    function formatUptime(seconds) {
        if (!seconds || seconds <= 0) return '0s';
        let s = seconds;
        const days = Math.floor(s / 86400); s -= days * 86400;
        const hours = Math.floor(s / 3600); s -= hours * 3600;
        const mins = Math.floor(s / 60);
        const parts = [];
        if (days > 0) parts.push(days + 'd');
        if (hours > 0) parts.push(hours + 'h');
        if (mins > 0) parts.push(mins + 'm');
        if (parts.length === 0) parts.push('0m');
        return parts.join(' ');
    }

    function formatBytesFromKb(kb) {
        const bytes = kb * 1024;
        if (bytes < 1024) return bytes + ' B';
        const kbVal = bytes / 1024;
        if (kbVal < 1024) return kbVal.toFixed(0) + ' KB';
        const mb = kbVal / 1024;
        if (mb < 1024) return mb.toFixed(2) + ' MB';
        const gb = mb / 1024;
        if (gb < 1024) return gb.toFixed(2) + ' GB';
        const tb = gb / 1024;
        return tb.toFixed(2) + ' TB';
    }

    function renderDetails(root, overview) {
        if (!root) return;
        if (!overview) {
            root.innerHTML = '<p class="text-muted">No capture selected.</p>';
            return;
        }

        const specs = overview.specs || {};
        const system = specs.system || {};
        const os = specs.os || {};
        const cpu = specs.cpu || {};
        const memory = specs.memory || {};
        const load = specs.load || {};
        const uptime = specs.uptime || {};
        const extra = specs.extra || {};
        const volumes = overview.volumes || [];
        const packages = overview.packages || [];
        const deps = overview.dependencies || [];
        const dbStorage = overview.dbStorage;

        const uptimeFriendly = uptime.uptimeSeconds ? formatUptime(uptime.uptimeSeconds) : 'N/A';
        const totalMb = memory.ramMbTotal || 0;
        const usedMb = memory.ramMbUsed || 0;
        const pctUsed = totalMb > 0 ? Math.round((usedMb * 100) / totalMb) : 0;

        root.innerHTML = `
            <div class="ss-inner-tabs">
                <button class="ss-inner-tab-button active" data-tab="system">System Specs</button>
                <button class="ss-inner-tab-button" data-tab="packages">Packages</button>
                <button class="ss-inner-tab-button" data-tab="dependencies">Dependencies</button>
                <button class="ss-inner-tab-button" data-tab="storage">Storage</button>
            </div>

            <div class="ss-inner-panel active" data-tab="system">
                <div class="ss-grid-3">
                    <div class="ss-card">
                        <div class="ss-card-title">System</div>
                        <div>Hostname: <strong>${system.hostname || ''}</strong></div>
                        <div>Private IP: <strong>${system.ipAddressPrivate || ''}</strong></div>
                    </div>
                    <div class="ss-card">
                        <div class="ss-card-title">Operating System</div>
                        <div>Name: ${os.osName || ''}</div>
                        <div>Version: ${os.osVersion || ''}</div>
                        <div>Kernel: ${os.kernel || ''}</div>
                    </div>
                    <div class="ss-card">
                        <div class="ss-card-title">CPU / Memory / Load</div>
                        <div>CPU cores: ${cpu.cores != null ? cpu.cores : 'N/A'}</div>
                        <div>Memory: ${usedMb} MB / ${totalMb} MB (${pctUsed}%)</div>
                        <div>Load: ${load.load1 || '-'} / ${load.load5 || '-'} / ${load.load15 || '-'}</div>
                        <div>Uptime: ${uptimeFriendly}</div>
                    </div>
                </div>

                <div class="ss-card mt-12">
                    <div class="ss-card-title">/etc/hosts</div>
                    <div class="ss-pre">${extra.etcHosts || ''}</div>
                </div>
                <div class="ss-card mt-12">
                    <div class="ss-card-title">ifconfig</div>
                    <div class="ss-pre">${extra.ifconfig || ''}</div>
                </div>
                <div class="ss-card mt-12">
                    <div class="ss-card-title">route -n</div>
                    <div class="ss-pre">${extra.route || ''}</div>
                </div>
            </div>

            <div class="ss-inner-panel" data-tab="packages">
                ${renderPackagesTable(packages, 'packages')}
            </div>

            <div class="ss-inner-panel" data-tab="dependencies">
                ${renderDependenciesTable(deps, 'deps')}
            </div>

            <div class="ss-inner-panel" data-tab="storage">
                ${renderStorageTable(volumes, dbStorage)}
            </div>
        `;

        window.ServerScopeTabs.initDetailsInnerTabs();
        attachPackagesHandlers(root, packages, 'packages');
        attachDependenciesHandlers(root, deps, 'deps');
    }

    function renderPackagesTable(packages, prefix) {
        return `
            <div class="ss-table-wrapper" id="${prefix}-wrapper">
                <div class="ss-table-toolbar">
                    <input type="text" id="${prefix}-search" placeholder="Search packages..."
                           style="font-size:11px;padding:4px 8px;border-radius:999px;border:1px solid rgba(148,163,184,0.6);width:220px;">
                    <div class="right">
                        <label style="font-size:11px;">
                            Page size
                            <select id="${prefix}-page-size">
                                ${(window.ServerScopeState.pageSizeOptions || [25,50,100]).map(sz =>
                                    `<option value="${sz}">${sz}</option>`
                                ).join('')}
                            </select>
                        </label>
                    </div>
                </div>
                <table class="ss-table" id="${prefix}-table">
                    <thead>
                        <tr>
                            <th>Full Name</th>
                            <th>Base Name</th>
                            <th>Version</th>
                            <th>Release</th>
                            <th>Arch</th>
                        </tr>
                    </thead>
                    <tbody></tbody>
                </table>
                <div class="ss-table-footer">
                    <button id="${prefix}-prev">Previous</button>
                    <span id="${prefix}-page-info"></span>
                    <button id="${prefix}-next">Next</button>
                </div>
            </div>
        `;
    }

    function renderDependenciesTable(deps, prefix) {
        return `
            <div class="ss-table-wrapper" id="${prefix}-wrapper">
                <div class="ss-table-toolbar">
                    <input type="text" id="${prefix}-search" placeholder="Search dependencies..."
                           style="font-size:11px;padding:4px 8px;border-radius:999px;border:1px solid rgba(148,163,184,0.6);width:220px;">
                    <div class="right">
                        <label style="font-size:11px;">
                            Page size
                            <select id="${prefix}-page-size">
                                ${(window.ServerScopeState.pageSizeOptions || [25,50,100]).map(sz =>
                                    `<option value="${sz}">${sz}</option>`
                                ).join('')}
                            </select>
                        </label>
                    </div>
                </div>
                <table class="ss-table" id="${prefix}-table">
                    <thead>
                        <tr>
                            <th>Module</th>
                            <th>Name</th>
                            <th>Required Package</th>
                            <th>Status</th>
                            <th>Details</th>
                        </tr>
                    </thead>
                    <tbody></tbody>
                </table>
                <div class="ss-table-footer">
                    <button id="${prefix}-prev">Previous</button>
                    <span id="${prefix}-page-info"></span>
                    <button id="${prefix}-next">Next</button>
                </div>
            </div>
        `;
    }

    function renderStorageTable(volumes, dbStorage) {
        return `
            <div class="ss-card">
                <div class="ss-card-title">Server Volumes</div>
                ${
                    volumes.length === 0
                        ? '<p class="text-muted">No volumes captured.</p>'
                        : `<table class="ss-table">
                               <thead>
                                   <tr>
                                       <th>Filesystem</th>
                                       <th>Mount</th>
                                       <th>Size</th>
                                       <th>Used</th>
                                       <th>Usage</th>
                                   </tr>
                               </thead>
                               <tbody>
                                   ${volumes.map(v => {
                                       const used = v.usedKb || 0;
                                       const size = v.sizeKb || 0;
                                       const pct = v.usePercent || 0;
                                       const cls = pct >= 90 ? 'ss-usage-danger' : (pct >= 75 ? 'ss-usage-warn' : 'ss-usage-ok');
                                       return `
                                           <tr>
                                               <td>${v.filesystem}</td>
                                               <td>${v.mountPoint}</td>
                                               <td>${formatBytesFromKb(size)}</td>
                                               <td>${formatBytesFromKb(used)}</td>
                                               <td>
                                                   <div class="ss-usage-bar ${cls}">
                                                       <div class="ss-usage-bar-inner" style="width:${Math.min(pct, 100)}%"></div>
                                                   </div>
                                                   ${pct}%
                                               </td>
                                           </tr>
                                       `;
                                   }).join('')}
                               </tbody>
                           </table>`
                }
            </div>
            <div class="ss-card mt-12">
                <div class="ss-card-title">Database Storage</div>
                ${
                    !dbStorage
                        ? '<p class="text-muted">DB storage info unavailable.</p>'
                        : (!dbStorage.dbRunning
                            ? `<p class="text-muted">${dbStorage.message || 'DB not running for this server.'}</p>`
                            : `<table class="ss-table">
                                   <thead><tr><th>Database</th><th>Size</th></tr></thead>
                                   <tbody>
                                       ${dbStorage.databases.map(d => `
                                           <tr><td>${d.name}</td><td>${d.sizeHuman}</td></tr>
                                       `).join('')}
                                   </tbody>
                               </table>`
                          )
                }
            </div>
        `;
    }

    // Paging + search for packages/deps

    function attachPackagesHandlers(root, packages, prefix) {
        const searchInput = root.querySelector('#' + prefix + '-search');
        const pageSizeSelect = root.querySelector('#' + prefix + '-page-size');
        const tableBody = root.querySelector('#' + prefix + '-table tbody');
        const prevBtn = root.querySelector('#' + prefix + '-prev');
        const nextBtn = root.querySelector('#' + prefix + '-next');
        const pageInfo = root.querySelector('#' + prefix + '-page-info');

        let page = 0;
        let pageSize = (window.ServerScopeState.pageSizeOptions || [25, 50, 100])[0] || 25;
        let filterText = '';

        function apply() {
            const ft = filterText.toLowerCase();
            const filtered = packages.filter(p =>
                (p.name || '').toLowerCase().includes(ft) ||
                (p.pkgName || '').toLowerCase().includes(ft) ||
                (p.version || '').toLowerCase().includes(ft) ||
                (p.release || '').toLowerCase().includes(ft) ||
                (p.arch || '').toLowerCase().includes(ft)
            );
            const total = filtered.length;
            const maxPage = total === 0 ? 0 : Math.max(0, Math.ceil(total / pageSize) - 1);
            if (page > maxPage) page = maxPage;
            const start = page * pageSize;
            const end = Math.min(start + pageSize, total);
            const items = filtered.slice(start, end);

            tableBody.innerHTML = items.length === 0
                ? '<tr><td colspan="5" class="text-muted">No packages match.</td></tr>'
                : items.map(p => `
                    <tr>
                        <td>${p.name || ''}</td>
                        <td>${p.pkgName || ''}</td>
                        <td>${p.version || ''}</td>
                        <td>${p.release || ''}</td>
                        <td>${p.arch || ''}</td>
                    </tr>
                `).join('');

            pageInfo.textContent = total === 0
                ? 'No results'
                : `Showing ${start + 1}-${end} of ${total}`;
            prevBtn.disabled = page === 0;
            nextBtn.disabled = page >= maxPage;
        }

        searchInput.addEventListener('input', () => {
            filterText = searchInput.value || '';
            page = 0;
            apply();
        });

        pageSizeSelect.addEventListener('change', () => {
            pageSize = parseInt(pageSizeSelect.value, 10) || 25;
            page = 0;
            apply();
        });

        prevBtn.addEventListener('click', () => {
            if (page > 0) {
                page--;
                apply();
            }
        });

        nextBtn.addEventListener('click', () => {
            page++;
            apply();
        });

        apply();
    }

    function attachDependenciesHandlers(root, deps, prefix) {
        const searchInput = root.querySelector('#' + prefix + '-search');
        const pageSizeSelect = root.querySelector('#' + prefix + '-page-size');
        const tableBody = root.querySelector('#' + prefix + '-table tbody');
        const prevBtn = root.querySelector('#' + prefix + '-prev');
        const nextBtn = root.querySelector('#' + prefix + '-next');
        const pageInfo = root.querySelector('#' + prefix + '-page-info');

        let page = 0;
        let pageSize = (window.ServerScopeState.pageSizeOptions || [25, 50, 100])[0] || 25;
        let filterText = '';

        function apply() {
            const ft = filterText.toLowerCase();
            const filtered = deps.filter(d =>
                (d.module || '').toLowerCase().includes(ft) ||
                (d.name || '').toLowerCase().includes(ft) ||
                (d.requiredPackageName || '').toLowerCase().includes(ft) ||
                (d.status || '').toLowerCase().includes(ft) ||
                (d.details || '').toLowerCase().includes(ft)
            );
            const total = filtered.length;
            const maxPage = total === 0 ? 0 : Math.max(0, Math.ceil(total / pageSize) - 1);
            if (page > maxPage) page = maxPage;
            const start = page * pageSize;
            const end = Math.min(start + pageSize, total);
            const items = filtered.slice(start, end);

            tableBody.innerHTML = items.length === 0
                ? '<tr><td colspan="5" class="text-muted">No dependencies match.</td></tr>'
                : items.map(d => `
                    <tr>
                        <td>${d.module || ''}</td>
                        <td>${d.name || ''}</td>
                        <td>${d.requiredPackageName || ''}</td>
                        <td>${d.status || ''}</td>
                        <td>${(d.details || '').split('\n')[0]}</td>
                    </tr>
                `).join('');

            pageInfo.textContent = total === 0
                ? 'No results'
                : `Showing ${start + 1}-${end} of ${total}`;
            prevBtn.disabled = page === 0;
            nextBtn.disabled = page >= maxPage;
        }

        searchInput.addEventListener('input', () => {
            filterText = searchInput.value || '';
            page = 0;
            apply();
        });

        pageSizeSelect.addEventListener('change', () => {
            pageSize = parseInt(pageSizeSelect.value, 10) || 25;
            page = 0;
            apply();
        });

        prevBtn.addEventListener('click', () => {
            if (page > 0) {
                page--;
                apply();
            }
        });

        nextBtn.addEventListener('click', () => {
            page++;
            apply();
        });

        apply();
    }

    window.ServerScopeDetails = {
        renderDetails
    };
})();
