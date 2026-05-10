/*
 * ============================================================
 * app.js — Common Application Logic
 * ============================================================
 * Initializes the navbar based on auth state on every page.
 * ============================================================
 */

document.addEventListener('DOMContentLoaded', () => {
    initNavbar();
    updateCartCount();
});

function initNavbar() {
    const navLinks = document.getElementById('nav-links');
    const navUserInfo = document.getElementById('nav-user-info');
    if (!navLinks) return;

    const user = getCurrentUser();

    if (user && isLoggedIn()) {
        // Build role-specific navigation
        let links = '';

        switch (user.role) {
            case 'CUSTOMER':
                links = `
                    <a href="/shops.html">🏪 Shops</a>
                    <a href="/products.html">📦 Products</a>
                    <a href="/orders.html">📋 My Orders</a>
                `;
                break;
            case 'SHOPKEEPER':
                links = `
                    <a href="/dashboard.html">📊 Dashboard</a>
                    <a href="/shops.html">🏪 Shops</a>
                    <a href="/products.html">📦 Products</a>
                `;
                break;
            case 'DELIVERY_PARTNER':
                links = `
                    <a href="/dashboard.html">🚚 Deliveries</a>
                `;
                break;
            case 'ADMIN':
                links = `
                    <a href="/admin.html">⚙️ Admin</a>
                    <a href="/shops.html">🏪 Shops</a>
                `;
                break;
        }

        links += '<a href="#" onclick="logout()" class="btn-nav">Logout</a>';
        navLinks.innerHTML = links;

        // Show user badge
        if (navUserInfo) {
            const badgeClass = 'badge-' + user.role.toLowerCase().replace('_', '');
            navUserInfo.innerHTML = `
                <span>${user.name}</span>
                <span class="user-badge ${badgeClass}">${user.role.replace('_', ' ')}</span>
            `;
        }
    } else {
        navLinks.innerHTML = `
            <a href="/shops.html">🏪 Shops</a>
            <a href="/products.html">📦 Products</a>
            <a href="/login.html" class="btn-nav">Login</a>
        `;
        if (navUserInfo) navUserInfo.innerHTML = '';
    }
}
