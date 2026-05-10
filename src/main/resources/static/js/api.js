/*
 * ============================================================
 * api.js — API Utility Module
 * ============================================================
 * Centralized functions for making HTTP requests to the backend.
 * All API calls go through these helper functions which
 * automatically attach the JWT token from localStorage.
 * ============================================================
 */

const API_BASE = '/api';

/**
 * Get the JWT token from localStorage.
 * This token is stored after successful login/registration.
 */
function getToken() {
    return localStorage.getItem('token');
}

/**
 * Get the current user's info from localStorage.
 */
function getCurrentUser() {
    const user = localStorage.getItem('user');
    return user ? JSON.parse(user) : null;
}

/**
 * Save auth data after login/registration.
 */
function saveAuth(data) {
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify({
        userId: data.userId,
        name: data.name,
        email: data.email,
        role: data.role
    }));
}

/**
 * Clear auth data (logout).
 */
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    localStorage.removeItem('cart');
    window.location.href = '/login.html';
}

/**
 * Check if user is logged in.
 */
function isLoggedIn() {
    return !!getToken();
}

/**
 * Make an authenticated API request.
 *
 * HOW fetch() WORKS:
 *   fetch(url, options) returns a Promise.
 *   A Promise represents a value that will be available in the future.
 *   We use async/await to wait for the Promise to resolve.
 *
 * @param {string} endpoint - API endpoint (e.g., '/auth/login')
 * @param {string} method - HTTP method (GET, POST, PUT, DELETE)
 * @param {object} body - Request body (for POST/PUT)
 * @returns {object} Parsed JSON response
 */
async function apiRequest(endpoint, method = 'GET', body = null) {
    const headers = {
        'Content-Type': 'application/json'
    };

    // Attach JWT token if available
    const token = getToken();
    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    const options = {
        method: method,
        headers: headers
    };

    // Only attach body for POST/PUT requests
    if (body && (method === 'POST' || method === 'PUT')) {
        options.body = JSON.stringify(body);
    }

    try {
        const response = await fetch(API_BASE + endpoint, options);

        // Handle non-JSON responses
        const contentType = response.headers.get('content-type');
        if (contentType && contentType.includes('application/json')) {
            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || data.error || 'Request failed');
            }

            return data;
        } else {
            const text = await response.text();
            if (!response.ok) {
                throw new Error(text || 'Request failed');
            }
            return { message: text };
        }
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

/* ---- Cart Helpers (stored in localStorage) ---- */

function getCart() {
    const cart = localStorage.getItem('cart');
    return cart ? JSON.parse(cart) : [];
}

function saveCart(cart) {
    localStorage.setItem('cart', JSON.stringify(cart));
}

function addToCart(product) {
    const cart = getCart();
    const existing = cart.find(item => item.productId === product.id);

    if (existing) {
        existing.quantity += 1;
    } else {
        cart.push({
            productId: product.id,
            productName: product.name,
            price: product.price,
            shopId: product.shopId,
            shopName: product.shopName,
            quantity: 1
        });
    }

    saveCart(cart);
    updateCartCount();
}

function removeFromCart(productId) {
    let cart = getCart();
    cart = cart.filter(item => item.productId !== productId);
    saveCart(cart);
    updateCartCount();
}

function updateCartItemQty(productId, delta) {
    const cart = getCart();
    const item = cart.find(i => i.productId === productId);
    if (item) {
        item.quantity += delta;
        if (item.quantity <= 0) {
            removeFromCart(productId);
            return;
        }
    }
    saveCart(cart);
    updateCartCount();
}

function clearCart() {
    localStorage.removeItem('cart');
    updateCartCount();
}

function getCartTotal() {
    return getCart().reduce((sum, item) => sum + (item.price * item.quantity), 0);
}

function updateCartCount() {
    const countEl = document.getElementById('cart-count');
    if (countEl) {
        const cart = getCart();
        const total = cart.reduce((sum, item) => sum + item.quantity, 0);
        countEl.textContent = total;
        countEl.style.display = total > 0 ? 'flex' : 'none';
    }
}

/* ---- UI Helpers ---- */

function showAlert(containerId, message, type = 'success') {
    const container = document.getElementById(containerId);
    if (!container) return;
    container.className = `alert alert-${type} show`;
    container.textContent = message;
    setTimeout(() => { container.classList.remove('show'); }, 4000);
}

function getStatusBadge(status) {
    const s = status.toLowerCase();
    return `<span class="status-badge status-${s}">● ${status.replace('_', ' ')}</span>`;
}
