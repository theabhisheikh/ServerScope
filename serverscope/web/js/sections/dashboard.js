// Dashboard rendering (summary cards, storage, recent captures, compare)

(function () {

    const state = window.ServerScopeState;
    const api = window.ServerScopeApi;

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

    function getUsageClass(percent) {
        if (percent >= 90) return 'ss-usage-danger';
        if (percent >= 75) return 'ss-usage-warn';
        return 'ss-usage-ok';
    }

    function toNumber(value) {
        const n = parseFloat(value);
        return Number.isFinite(n) ? n : 0;
    }

    function formatCaptureTime(value) {
        if (!value) return '';
        if (typeof value === 'string' && !value.includes('T')) {
            // Already formatted, trust backend
            return value;
        }
        const d = new Date(value);
        if (isNaN(d.getTime())) return value;
        return d.toLocaleString(); // browser-local timezone (closest to "server timezone" we can do on frontend)
    }

    function renderDashboard(root, overview) {
        if (!root) return;

        if (!overview) {
            root.innerHTML = '<p class="text-muted">No capture data yet for this server.</p>';
            return;
        }

        const customer = overview.customer;
        const server = overview.server;
        const capture = overview.capture;
        const specs = overview.specs || {};
        const volumesImportant = overview.volumesImportant || [];
        const keyPackages = overview.keyPackages || [];
        const recent = overview.capturesRecent || [];

        const publicIps = (specs.system && specs.system.publicIps) || [];
        const mem = specs.memory || {};
        const load = specs.load || {};
        const uptime = specs.uptime || {};
        const uptimeFriendly = uptime.uptimeSeconds ? formatUptime(uptime.uptimeSeconds) : 'N/A';

        // Memory
        const totalMb = mem.ramMbTotal || 0;
        const usedMb = mem.ramMbUsed || 0;
        const pctUsed = totalMb > 0 ? Math.round((usedMb * 100) / totalMb) : 0;

        // Load chart values (scale up to max 5.0)
        const load1 = toNumber(load.load1 || '0');
        const load5 = toNumber(load.load5 || '0');
        const load15 = toNumber(load.load15 || '0');
        const l1Pct = Math.max(0, Math.min(100, load1 * 20));
        const l5Pct = Math.max(0, Math.min(100, load5 * 20));
        const l15Pct = Math.max(0, Math.min(100, load15 * 20));

        // Selected capture status badge
        let captureBadgeClass = 'badge-neutral';
        if (capture.status === 'running') captureBadgeClass = 'badge-warning';
        else if (capture.status === 'success') captureBadgeClass = 'badge-success';
        else if (capture.status === 'failed') captureBadgeClass = 'badge-danger';

        const selectedCaptureId = capture.id;

        root.innerHTML = `
            <div class="ss-grid-3">
                <div class="ss-card">
                    <div class="ss-card-header">
                        <div>
                            <div class="ss-card-title">Selection</div>
                            <div class="ss-card-subtitle">Customer &amp; server</div>
                        </div>
                    </div>
                    <div class="ss-metric-large">${customer.name}</div>
                    <div>${server.hostname} (${server.ipAddressPrivate || 'N/A'})</div>
                </div>

                <div class="ss-card">
                    <div class="ss-card-header">
                        <div>
                            <div class="ss-card-title">Selected Capture</div>
                            <div class="ss-card-subtitle">ID #${selectedCaptureId}</div>
                        </div>
                        <span class="badge ${captureBadgeClass}">${capture.status}</span>
                    </div>
                    <div class="ss-metadata-row">
                        <span>Type</span>
                        <span>${
                            capture.triggeredBy === 'serverscope-ui'
                                ? 'WEB'
                                : (capture.triggerLabel || 'Manual')
                        }</span>
                    </div>
                    <div class="ss-metadata-row">
                        <span>Triggered by</span>
                        <span>${capture.triggeredBy || 'N/A'}</span>
                    </div>
                    <div class="ss-metadata-row">
                        <span>Started</span>
                        <span>${formatCaptureTime(capture.startedAt)}</span>
                    </div>
                    <div class="ss-metadata-row">
                        <span>Ended</span>
                        <span>${formatCaptureTime(capture.endedAt)}</span>
                    </div>
                </div>

                <div class="ss-card">
                    <div class="ss-card-header">
                        <div>
                            <div class="ss-card-title">Memory &amp; Load</div>
                            <div class="ss-card-subtitle">Current snapshot</div>
                        </div>
                    </div>
                    <div class="ss-card-health-content">
                        <div class="ss-chart-donut" style="--ss-donut-value:${pctUsed}%;">
                            <div class="ss-chart-donut-center">
                                <div class="ss-chart-donut-value">${pctUsed}%</div>
                                <div class="ss-chart-donut-label">Memory used</div>
                            </div>
                        </div>
                        <div class="ss-health-text">
                            <div><strong>${usedMb} MB</strong> of <strong>${totalMb} MB</strong></div>
                            <div>Uptime: ${uptimeFriendly}</div>
                            <div class="ss-chart-bars">
                                <div class="ss-chart-bar">
                                    <div class="ss-chart-bar-fill" style="height:${l1Pct}%;"></div>
                                </div>
                                <div class="ss-chart-bar">
                                    <div class="ss-chart-bar-fill" style="height:${l5Pct}%;"></div>
                                </div>
                                <div class="ss-chart-bar">
                                    <div class="ss-chart-bar-fill" style="height:${l15Pct}%;"></div>
                                </div>
                            </div>
                            <div class="ss-chart-bar-labels">
                                <span>1m: ${load.load1 || '-'}</span>
                                <span>5m: ${load.load5 || '-'}</span>
                                <span>15m: ${load.load15 || '-'}</span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="ss-grid-2 mt-16">
                <div class="ss-card">
                    <div class="ss-card-header">
                        <div>
                            <div class="ss-card-title">Public IPs</div>
                            <div class="ss-card-subtitle">Unique addresses detected</div>
                        </div>
                    </div>
                    <div>
                        ${
                            publicIps.length === 0
                                ? '<span class="text-muted">No public IP detected</span>'
                                : `<div class="ss-chip-row">${
                                      publicIps.map(ip => `<span class="ss-chip">${ip}</span>`).join('')
                                  }</div>`
                        }
                    </div>
                </div>

                <div class="ss-card">
                    <div class="ss-card-header">
                        <div>
                            <div class="ss-card-title">Key Packages</div>
                            <div class="ss-card-subtitle">From configured RPM groups</div>
                        </div>
                    </div>
                    <pre class="ss-pre">${
                        keyPackages.length === 0
                            ? 'No key packages detected for this capture.'
                            : keyPackages.map(p => p.name || p.pkgName).join('\n')
                    }</pre>
                </div>
            </div>

            <div class="ss-card mt-16">
                <div class="ss-card-header">
                    <div>
                        <div class="ss-card-title">Storage (Important)</div>
                        <div class="ss-card-subtitle">Configured mount points only</div>
                    </div>
                </div>
                <div class="mt-8">
                    ${
                        volumesImportant.length === 0
                            ? '<p class="text-muted">No important mount points found for this capture.</p>'
                            : volumesImportant.map(v => {
                                const used = v.usedKb || 0;
                                const size = v.sizeKb || 0;
                                const pct = v.usePercent || 0;
                                const cls = getUsageClass(pct);
                                return `
                                    <div class="mt-8">
                                        <div><strong>${v.mountPoint}</strong> (${v.filesystem})</div>
                                        <div>${formatBytesFromKb(used)} used / ${formatBytesFromKb(size)} (${pct}%)</div>
                                        <div class="ss-usage-bar ${cls}">
                                            <div class="ss-usage-bar-inner" style="width:${Math.min(pct, 100)}%"></div>
                                        </div>
                                    </div>
                                `;
                            }).join('')
                    }
                </div>
            </div>

            <div class="mt-16">
                ${renderRecentCapturesSection(overview)}
            </div>
        `;

        attachRecentCapturesHandlers(overview);
    }

    function renderRecentCapturesSection(overview) {
        const captures = overview.capturesRecent || [];

        // Page size options; ensure valid
        const rawOptions = (state.pageSizeOptions && state.pageSizeOptions.length
            ? state.pageSizeOptions
            : [10, 25, 50, 100]);
        const pageSizeOptions = rawOptions
            .map(v => parseInt(v, 10))
            .filter(v => Number.isFinite(v) && v > 0);

        if (!pageSizeOptions.length) {
            pageSizeOptions.push(10, 25, 50, 100);
        }

        if (!pageSizeOptions.includes(state.recentCapturesPageSize)) {
            state.recentCapturesPageSize = pageSizeOptions[0];
        }

        const pageSize = state.recentCapturesPageSize || 10;
        const page = Math.max(0, state.recentCapturesPage || 0);

        const total = captures.length;
        const maxPage = total === 0 ? 0 : Math.max(0, Math.ceil(total / pageSize) - 1);
        const clampedPage = Math.min(page, maxPage);

        const start = clampedPage * pageSize;
        const end = Math.min(start + pageSize, total);
        const pageItems = captures.slice(start, end);

        const compareDisabled = state.compareSelection.length !== 2;

        return `
            <div class="ss-table-wrapper" id="recent-captures-wrapper">
                <div class="ss-table-toolbar">
                    <small>${
                        total === 0
                            ? 'Recent captures'
                            : `Recent captures (showing ${start + 1}-${end} of ${total})`
                    }</small>
                    <div class="right">
                        <label style="font-size:11px;">
                            Page size
                            <select id="recent-page-size">
                                ${pageSizeOptions.map(sz =>
                                    `<option value="${sz}" ${sz === pageSize ? 'selected' : ''}>${sz}</option>`
                                ).join('')}
                            </select>
                        </label>
                        <button id="compare-button" ${compareDisabled ? 'disabled' : ''}>Compare</button>
                    </div>
                </div>
                <table class="ss-table" id="recent-captures-table">
                    <thead>
                        <tr>
                            <th></th>
                            <th>ID</th>
                            <th>Status</th>
                            <th>Type</th>
                            <th>Started</th>
                            <th>Ended</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${
                            pageItems.length === 0
                                ? '<tr><td colspan="6" class="text-muted">No captures yet.</td></tr>'
                                : pageItems.map(c => {
                                    const isSelected = c.id === (state.selectedCaptureId || overview.capture.id);
                                    const isCompare = state.compareSelection.includes(c.id);
                                    const rowCls = [
                                        isSelected ? 'ss-table-row-selected' : '',
                                        isCompare ? 'ss-table-row-compare' : ''
                                    ].join(' ').trim();

                                    const typeLabel = c.triggeredBy === 'serverscope-ui'
                                        ? 'WEB'
                                        : (c.triggerLabel || 'Manual');

                                    return `
                                        <tr class="${rowCls}" data-capture-id="${c.id}">
                                            <td><input type="checkbox" class="capture-select" data-capture-id="${c.id}"
                                                ${isCompare ? 'checked' : ''}></td>
                                            <td>${c.id}</td>
                                            <td>${c.status}</td>
                                            <td>${typeLabel}</td>
                                            <td>${formatCaptureTime(c.startedAt)}</td>
                                            <td>${formatCaptureTime(c.endedAt)}</td>
                                        </tr>
                                    `;
                                }).join('')
                        }
                    </tbody>
                </table>
                <div class="ss-table-footer">
                    <button id="recent-prev" ${clampedPage === 0 ? 'disabled' : ''}>Previous</button>
                    <span>Page ${clampedPage + 1} of ${maxPage + 1}</span>
                    <button id="recent-next" ${clampedPage >= maxPage ? 'disabled' : ''}>Next</button>
                </div>
            </div>
            <div id="compare-container"></div>
        `;
    }

    function attachRecentCapturesHandlers(overview) {
        const captures = overview.capturesRecent || [];
        const wrapper = document.getElementById('recent-captures-wrapper');
        if (!wrapper) return;

        const pageSizeSelect = wrapper.querySelector('#recent-page-size');
        const prevBtn = wrapper.querySelector('#recent-prev');
        const nextBtn = wrapper.querySelector('#recent-next');
        const table = wrapper.querySelector('#recent-captures-table');
        const compareButton = wrapper.querySelector('#compare-button');

        if (pageSizeSelect) {
            pageSizeSelect.addEventListener('change', () => {
                state.recentCapturesPageSize = parseInt(pageSizeSelect.value, 10) || 10;
                state.recentCapturesPage = 0;
                renderDashboard(document.getElementById('tab-dashboard'), overview);
            });
        }

        if (prevBtn) {
            prevBtn.addEventListener('click', () => {
                if (state.recentCapturesPage > 0) {
                    state.recentCapturesPage--;
                    renderDashboard(document.getElementById('tab-dashboard'), overview);
                }
            });
        }

        if (nextBtn) {
            nextBtn.addEventListener('click', () => {
                const pageSize = state.recentCapturesPageSize || 10;
                const total = captures.length;
                const maxPage = total === 0 ? 0 : Math.max(0, Math.ceil(total / pageSize) - 1);
                if (state.recentCapturesPage < maxPage) {
                    state.recentCapturesPage++;
                    renderDashboard(document.getElementById('tab-dashboard'), overview);
                }
            });
        }

        if (table) {
            table.addEventListener('click', async (ev) => {
                const row = ev.target.closest('tr[data-capture-id]');
                const checkbox = ev.target.closest('.capture-select');
                const captureId = row ? Number(row.getAttribute('data-capture-id')) : null;

                // Compare selection via checkbox
                if (checkbox && captureId) {
                    toggleCompareSelection(captureId);
                    renderDashboard(document.getElementById('tab-dashboard'), overview);
                    return;
                }

                // Row click -> change selected capture
                if (row && captureId) {
                    state.selectedCaptureId = captureId;
                    const customer = state.selectedCustomer;
                    const server = state.selectedServer;
                    if (!customer || !server) return;
                    try {
                        const newOverview = await api.fetchOverviewByCapture(customer.code, server.code, captureId);
                        state.overview = newOverview;
                        state.selectedCaptureId = newOverview.capture.id;
                        // re-render dashboard + details from new overview
                        renderDashboard(document.getElementById('tab-dashboard'), newOverview);
                        window.ServerScopeDetails.renderDetails(document.getElementById('tab-details'), newOverview);
                    } catch (e) {
                        console.error(e);
                        alert('Failed to load capture: ' + e.message);
                    }
                }
            });
        }

        if (compareButton) {
            compareButton.addEventListener('click', () => {
                if (state.compareSelection.length !== 2) {
                    alert('Please select exactly 2 captures to compare.');
                    return;
                }
                performCompare(overview);
            });
        }
    }

    function toggleCompareSelection(captureId) {
        const idx = state.compareSelection.indexOf(captureId);
        if (idx >= 0) {
            state.compareSelection.splice(idx, 1);
        } else {
            if (state.compareSelection.length >= 2) {
                alert('Only select 2 records to compare.');
                return;
            }
            state.compareSelection.push(captureId);
        }
    }

    async function performCompare(currentOverview) {
        const customer = state.selectedCustomer;
        const server = state.selectedServer;
        if (!customer || !server) return;
        const [idA, idB] = state.compareSelection;
        try {
            const [ovA, ovB] = await Promise.all([
                api.fetchOverviewByCapture(customer.code, server.code, idA),
                api.fetchOverviewByCapture(customer.code, server.code, idB)
            ]);
            renderCompare(ovA, ovB);
        } catch (e) {
            console.error(e);
            alert('Failed to load comparison: ' + e.message);
        }
    }

    function renderCompare(ovA, ovB) {
        const container = document.getElementById('compare-container');
        if (!container) return;

        const specsA = ovA.specs || {};
        const specsB = ovB.specs || {};
        const sysA = specsA.system || {};
        const sysB = specsB.system || {};
        const extraA = specsA.extra || {};
        const extraB = specsB.extra || {};
        const memA = specsA.memory || {};
        const memB = specsB.memory || {};
        const loadA = specsA.load || {};
        const loadB = specsB.load || {};

        const upA = (specsA.uptime && specsA.uptime.uptimeSeconds) || 0;
        const upB = (specsB.uptime && specsB.uptime.uptimeSeconds) || 0;
        const upStrA = formatUptime(upA);
        const upStrB = formatUptime(upB);

        const volumesA = ovA.volumes || [];
        const volumesB = ovB.volumes || [];
        const pkgsA = ovA.packages || [];
        const pkgsB = ovB.packages || [];

        // Package diff: by pkgName + version
        function toPkgKey(p) {
            return (p.pkgName || p.name || '') + '@' + (p.version || '');
        }
        const setA = new Set(pkgsA.map(toPkgKey));
        const setB = new Set(pkgsB.map(toPkgKey));
        const onlyA = pkgsA.filter(p => !setB.has(toPkgKey(p)));
        const onlyB = pkgsB.filter(p => !setA.has(toPkgKey(p)));

        // volumes by mount point
        const mapVolA = new Map(volumesA.map(v => [v.mountPoint, v]));
        const mapVolB = new Map(volumesB.map(v => [v.mountPoint, v]));
        const allMounts = new Set([...mapVolA.keys(), ...mapVolB.keys()]);

        const rows = [];

        function addRow(label, valA, valB, options) {
            const opts = options || {};
            const a = (valA === undefined || valA === null) ? '' : String(valA);
            const b = (valB === undefined || valB === null) ? '' : String(valB);
            if (a === b) return; // only show differences
            rows.push({
                label,
                a,
                b,
                pre: !!opts.pre
            });
        }

        addRow('Hostname', sysA.hostname, sysB.hostname);
        addRow('Private IP', sysA.ipAddressPrivate, sysB.ipAddressPrivate);
        addRow('Uptime', upStrA, upStrB);
        addRow('Memory used (MB)',
            `${memA.ramMbUsed || 0} / ${memA.ramMbTotal || 0}`,
            `${memB.ramMbUsed || 0} / ${memB.ramMbTotal || 0}`
        );
        addRow('Load 1m', loadA.load1, loadB.load1);
        addRow('Load 5m', loadA.load5, loadB.load5);
        addRow('Load 15m', loadA.load15, loadB.load15);

        const pubA = (sysA.publicIps || []).join(', ');
        const pubB = (sysB.publicIps || []).join(', ');
        addRow('Public IPs', pubA, pubB);

        // Storage differences per mount
        Array.from(allMounts).forEach(mp => {
            const va = mapVolA.get(mp);
            const vb = mapVolB.get(mp);
            const sa = va
                ? `${formatBytesFromKb(va.usedKb || 0)} / ${formatBytesFromKb(va.sizeKb || 0)} (${va.usePercent || 0}%)`
                : 'N/A';
            const sb = vb
                ? `${formatBytesFromKb(vb.usedKb || 0)} / ${formatBytesFromKb(vb.sizeKb || 0)} (${vb.usePercent || 0}%)`
                : 'N/A';
            addRow(`Storage: ${mp}`, sa, sb);
        });

        // Packages only in each capture
        if (onlyA.length > 0) {
            addRow(`Packages only in #${ovA.capture.id}`,
                onlyA.map(p => p.name || p.pkgName).join('\n'),
                '',
                { pre: true }
            );
        }
        if (onlyB.length > 0) {
            addRow(`Packages only in #${ovB.capture.id}`,
                '',
                onlyB.map(p => p.name || p.pkgName).join('\n'),
                { pre: true }
            );
        }

        // /etc/hosts, ifconfig, route -n
        addRow('/etc/hosts', extraA.etcHosts || '', extraB.etcHosts || '', { pre: true });
        addRow('ifconfig', extraA.ifconfig || '', extraB.ifconfig || '', { pre: true });
        addRow('route -n', extraA.route || '', extraB.route || '', { pre: true });

        container.innerHTML = `
            <div class="ss-compare-container">
                <div class="ss-compare-header">
                    <div>
                        <strong>Compare Captures</strong>
                        <div class="ss-compare-subtitle">
                            Capture #${ovA.capture.id} vs Capture #${ovB.capture.id}
                        </div>
                    </div>
                    <div class="ss-compare-badge">Showing differences only</div>
                </div>
                <table class="ss-table ss-compare-table">
                    <thead>
                        <tr>
                            <th>Parameter</th>
                            <th>Capture #${ovA.capture.id}</th>
                            <th>Capture #${ovB.capture.id}</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${
                            rows.length === 0
                                ? '<tr><td colspan="3" class="text-muted">No differences detected between the two captures.</td></tr>'
                                : rows.map(row => `
                                    <tr>
                                        <td>${row.label}</td>
                                        <td>${
                                            row.pre
                                                ? `<div class="ss-pre">${row.a || ''}</div>`
                                                : (row.a || '')
                                        }</td>
                                        <td>${
                                            row.pre
                                                ? `<div class="ss-pre">${row.b || ''}</div>`
                                                : (row.b || '')
                                        }</td>
                                    </tr>
                                  `).join('')
                        }
                    </tbody>
                </table>
            </div>
        `;
    }

    window.ServerScopeDashboard = {
        renderDashboard
    };
})();
