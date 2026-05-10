/*
 * ============================================================
 * auth.js — Authentication Page Logic
 * ============================================================
 * Handles login and register form submissions.
 * ============================================================
 */

document.addEventListener('DOMContentLoaded', () => {
    // If already logged in, redirect to appropriate dashboard
    if (isLoggedIn()) {
        redirectToDashboard();
        return;
    }

    // Login form handler
    const loginForm = document.getElementById('login-form');
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = loginForm.querySelector('button[type="submit"]');
            btn.disabled = true;
            btn.innerHTML = '<span class="spinner"></span> Logging in...';

            try {
                const data = await apiRequest('/auth/login', 'POST', {
                    email: document.getElementById('email').value,
                    password: document.getElementById('password').value
                });

                saveAuth(data);
                showAlert('auth-alert', 'Login successful! Redirecting...', 'success');
                setTimeout(() => redirectToDashboard(), 800);

            } catch (error) {
                showAlert('auth-alert', error.message || 'Login failed', 'error');
                btn.disabled = false;
                btn.textContent = 'Sign In';
            }
        });
    }

    // Register form handler
    const registerForm = document.getElementById('register-form');
    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = registerForm.querySelector('button[type="submit"]');
            btn.disabled = true;
            btn.innerHTML = '<span class="spinner"></span> Creating account...';

            try {
                const data = await apiRequest('/auth/register', 'POST', {
                    name: document.getElementById('name').value,
                    email: document.getElementById('email').value,
                    password: document.getElementById('password').value,
                    role: document.getElementById('role').value,
                    phone: document.getElementById('phone').value || null
                });

                saveAuth(data);
                showAlert('auth-alert', 'Account created! Redirecting...', 'success');
                setTimeout(() => redirectToDashboard(), 800);

            } catch (error) {
                showAlert('auth-alert', error.message || 'Registration failed', 'error');
                btn.disabled = false;
                btn.textContent = 'Create Account';
            }
        });
    }
});

function redirectToDashboard() {
    const user = getCurrentUser();
    if (!user) {
        window.location.href = '/login.html';
        return;
    }

    switch (user.role) {
        case 'ADMIN':
            window.location.href = '/admin.html';
            break;
        case 'SHOPKEEPER':
            window.location.href = '/dashboard.html';
            break;
        case 'DELIVERY_PARTNER':
            window.location.href = '/dashboard.html';
            break;
        default:
            window.location.href = '/shops.html';
    }
}
