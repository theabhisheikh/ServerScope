// Simple fetch helpers

async function apiGet(path) {
    const resp = await fetch(path, {
        headers: { 'Accept': 'application/json' }
    });
    if (!resp.ok) {
        const text = await resp.text();
        throw new Error(`GET ${path} failed: ${resp.status} ${text}`);
    }
    return resp.json();
}

async function apiPost(path, body) {
    const resp = await fetch(path, {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(body || {})
    });
    const text = await resp.text();
    if (!resp.ok) {
        let message = text;
        try {
            const parsed = JSON.parse(text);
            message = parsed.message || text;
        } catch {
            // ignore
        }
        throw new Error(`POST ${path} failed: ${resp.status} ${message}`);
    }
    try {
        return JSON.parse(text);
    } catch {
        return {};
    }
}

// Domain API

async function fetchStatus() {
    return apiGet('/api/status');
}

async function fetchCustomers() {
    return apiGet('/api/customers');
}

async function fetchServers(customerCode) {
    return apiGet('/api/servers?customer_code=' + encodeURIComponent(customerCode));
}

async function fetchOverviewLatest(customerCode, serverCode) {
    const url = `/api/server/overview?customer_code=${encodeURIComponent(customerCode)}&server_code=${encodeURIComponent(serverCode)}`;
    return apiGet(url);
}

async function fetchOverviewByCapture(customerCode, serverCode, captureId) {
    const url = `/api/server/overview/by-capture?customer_code=${encodeURIComponent(customerCode)}&server_code=${encodeURIComponent(serverCode)}&capture_id=${encodeURIComponent(captureId)}`;
    return apiGet(url);
}

async function captureFull(customerCode, serverCode) {
    // Trigger type = "manual" so that recent captures show "Manual" (not "Web")
    return apiPost('/api/capture/full', {
        customerCode,
        serverCode,
        triggerType: 'manual',
        triggeredBy: 'serverscope-ui'
    });
}

async function login(username, password) {
    return apiPost('/api/login', { username, password });
}

window.ServerScopeApi = {
    fetchStatus,
    fetchCustomers,
    fetchServers,
    fetchOverviewLatest,
    fetchOverviewByCapture,
    captureFull,
    login
};
