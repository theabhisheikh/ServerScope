// Simple tab switching for main tabs and inner tabs

function initMainTabs() {
    const buttons = Array.from(document.querySelectorAll('.tab-button'));
    const panels = {};

    Array.from(document.querySelectorAll('.tab-panel')).forEach(panel => {
        const id = panel.id || '';
        const key = id.startsWith('tab-') ? id.substring(4) : id;
        if (key) {
            panels[key] = panel;
        }
    });

    buttons.forEach(btn => {
        btn.addEventListener('click', () => {
            const tab = btn.dataset.tab;
            buttons.forEach(b => b.classList.toggle('active', b === btn));
            Object.entries(panels).forEach(([name, panel]) => {
                if (!panel) return;
                panel.classList.toggle('active', name === tab);
            });
        });
    });
}

// Inner tabs in Details
function initDetailsInnerTabs() {
    const root = document.getElementById('tab-details');
    if (!root) return;
    const buttons = Array.from(root.querySelectorAll('.ss-inner-tab-button'));
    const panels = Array.from(root.querySelectorAll('.ss-inner-panel'));

    buttons.forEach(btn => {
        btn.addEventListener('click', () => {
            const tab = btn.dataset.tab;
            buttons.forEach(b => b.classList.toggle('active', b === btn));
            panels.forEach(p => p.classList.toggle('active', p.dataset.tab === tab));
        });
    });
}

window.ServerScopeTabs = {
    initMainTabs,
    initDetailsInnerTabs
};
