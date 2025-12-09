// Entry point for ServerScope UI

(function () {
    const state = window.ServerScopeState;
    const api = window.ServerScopeApi;

    async function init() {
        const loginView = document.getElementById('login-view');
        const appRoot = document.getElementById('app-root');
        const usernameEl = document.getElementById('header-username');
        const logoutBtn = document.getElementById('logout-button');

        // Always start with login screen; no auto-login from localStorage
        loginView.classList.remove('hidden');
        appRoot.classList.add('hidden');
        setupLogin(usernameEl, logoutBtn, loginView, appRoot);
    }

    function setupLogin(usernameEl, logoutBtn, loginView, appRoot) {
        const u = document.getElementById('login-username');
        const p = document.getElementById('login-password');
        const btn = document.getElementById('login-button');

        async function doLogin() {
            const user = u.value.trim();
            const pass = p.value.trim();
            if (!user || !pass) {
                alert('Enter a username and password.');
                return;
            }

            try {
                const resp = await api.login(user, pass);
                if (!resp || !resp.success) {
                    alert(resp && resp.message ? resp.message : 'Invalid credentials.');
                    return;
                }
            } catch (e) {
                alert('Login failed: ' + e.message);
                return;
            }

            state.loggedIn = true;
            state.username = user;

            loginView.classList.add('hidden');
            appRoot.classList.remove('hidden');
            usernameEl.textContent = user;
            logoutBtn.addEventListener('click', () => {
                // simple logout: reload page and show login again
                window.location.reload();
            });

            window.ServerScopeTabs.initMainTabs();
            setupCaptureButton();
            loadInitialData().catch(err => console.error(err));
        }

        btn.addEventListener('click', () => {
            doLogin().catch(e => console.error(e));
        });
        p.addEventListener('keypress', (ev) => {
            if (ev.key === 'Enter') {
                doLogin().catch(e => console.error(e));
            }
        });
    }

    async function loadInitialData() {
        const customerSelect = document.getElementById('customer-select');
        const serverSelect = document.getElementById('server-select');

        try {
            const customers = await api.fetchCustomers();
            state.customers = customers || [];
            if (state.customers.length === 0) {
                customerSelect.innerHTML = '<option>(no customers)</option>';
                return;
            }
            const firstCustomer = state.customers[0];
            state.selectedCustomer = firstCustomer;

            customerSelect.innerHTML = state.customers.map(c =>
                `<option value="${c.code}">${c.name}</option>`
            ).join('');
            customerSelect.value = firstCustomer.code;

            customerSelect.addEventListener('change', async () => {
                const code = customerSelect.value;
                const c = state.customers.find(x => x.code === code);
                state.selectedCustomer = c || null;
                await loadServersForSelectedCustomer();
            });

            await loadServersForSelectedCustomer();
        } catch (e) {
            console.error(e);
            alert('Failed to load customers: ' + e.message);
        }
    }

    async function loadServersForSelectedCustomer() {
        const customer = state.selectedCustomer;
        const serverSelect = document.getElementById('server-select');
        if (!customer) {
            serverSelect.innerHTML = '<option>(no servers)</option>';
            return;
        }
        try {
            const servers = await api.fetchServers(customer.code);
            state.servers = servers || [];
            if (state.servers.length === 0) {
                serverSelect.innerHTML = '<option>(no servers)</option>';
                return;
            }
            const firstServer = state.servers[0];
            state.selectedServer = firstServer;

            serverSelect.innerHTML = state.servers.map(s =>
                `<option value="${s.code}">${s.hostname} (${s.ipAddressPrivate || 'N/A'})</option>`
            ).join('');
            serverSelect.value = firstServer.code;

            serverSelect.addEventListener('change', async () => {
                const code = serverSelect.value;
                const s = state.servers.find(x => x.code === code);
                state.selectedServer = s || null;
                await loadOverviewLatest();
            });

            await loadOverviewLatest();
        } catch (e) {
            console.error(e);
            alert('Failed to load servers: ' + e.message);
        }
    }

    async function loadOverviewLatest() {
        const customer = state.selectedCustomer;
        const server = state.selectedServer;
        if (!customer || !server) return;

        try {
            const overview = await api.fetchOverviewLatest(customer.code, server.code);
            state.overview = overview;
            state.selectedCaptureId = overview.capture ? overview.capture.id : null;
            state.pageSizeOptions = overview.pageSizeOptions || state.pageSizeOptions;
            state.recentCapturesLimit = overview.recentCapturesLimit || state.recentCapturesLimit;

            window.ServerScopeDashboard.renderDashboard(document.getElementById('tab-dashboard'), overview);
            window.ServerScopeDetails.renderDetails(document.getElementById('tab-details'), overview);
        } catch (e) {
            console.error(e);
            alert('Failed to load overview: ' + e.message);
        }
    }

    function setupCaptureButton() {
        const button = document.getElementById('capture-button');
        const statusEl = document.getElementById('capture-status');

        button.addEventListener('click', async () => {
            const customer = state.selectedCustomer;
            const server = state.selectedServer;
            if (!customer || !server) {
                alert('Select a customer and server first.');
                return;
            }
            button.disabled = true;
            statusEl.textContent = 'Capture in progress...';
            try {
                const resp = await api.captureFull(customer.code, server.code);
                if (resp.success) {
                    statusEl.textContent = 'Capture completed successfully.';
                    await loadOverviewLatest();
                } else {
                    statusEl.textContent = 'Capture failed.';
                    console.error('Capture error:', resp);
                    alert('Capture failed. Check logs for details.');
                }
            } catch (e) {
                console.error(e);
                statusEl.textContent = 'Capture failed.';
                alert('Capture failed: ' + e.message);
            } finally {
                button.disabled = false;
                setTimeout(() => {
                    statusEl.textContent = '';
                }, 3000);
            }
        });
    }

    document.addEventListener('DOMContentLoaded', () => {
        init().catch(e => console.error(e));
    });
})();
