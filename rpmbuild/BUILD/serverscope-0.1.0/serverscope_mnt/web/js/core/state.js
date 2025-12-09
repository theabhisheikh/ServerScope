// Global UI state for ServerScope

window.ServerScopeState = {
    loggedIn: false,
    username: null,

    customers: [],
    servers: [],
    selectedCustomer: null, // {id, code, name, description}
    selectedServer: null,   // {id, code, hostname, ipAddressPrivate, ipAddressPublic}

    overview: null,         // last ServerOverviewResponse
    selectedCaptureId: null,

    recentCapturesPage: 0,
    recentCapturesPageSize: 10,

    compareSelection: [],   // capture IDs (max 2)

    // config from backend (page sizes etc.)
    pageSizeOptions: [25, 50, 100],
    recentCapturesLimit: 10
};
