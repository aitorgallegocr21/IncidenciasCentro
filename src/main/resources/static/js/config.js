// Configuración global y almacenamiento local del frontend
const STORAGE_KEYS = {
    BASE_URL: 'incidencias.apiBaseUrl',
    TOKEN: 'incidencias.jwt',
    HISTORY: 'incidencias.rawHistory'
};

const MAX_HISTORY_ITEMS = 60;

function getDefaultBaseUrl() {
    if (window.location.protocol === 'http:' || window.location.protocol === 'https:') {
        // Si se sirve desde Spring Boot (p. ej. localhost:8080), usar el mismo origen
        if (window.location.port === '8080' || window.location.port === '') {
            return window.location.origin;
        }
    }
    return 'http://localhost:8080';
}

function getApiBaseUrl() {
    const saved = localStorage.getItem(STORAGE_KEYS.BASE_URL);
    return (saved && saved.trim()) ? saved.trim().replace(/\/+$/, '') : getDefaultBaseUrl();
}

function setApiBaseUrl(url) {
    const clean = (url || '').trim().replace(/\/+$/, '');
    if (clean) {
        localStorage.setItem(STORAGE_KEYS.BASE_URL, clean);
    } else {
        localStorage.removeItem(STORAGE_KEYS.BASE_URL);
    }
    return getApiBaseUrl();
}

function getToken() {
    return localStorage.getItem(STORAGE_KEYS.TOKEN) || '';
}

function setToken(token) {
    if (token) {
        localStorage.setItem(STORAGE_KEYS.TOKEN, token);
    } else {
        localStorage.removeItem(STORAGE_KEYS.TOKEN);
    }
}

function decodeJwtPayload(token) {
    if (!token || typeof token !== 'string' || !token.includes('.')) {
        return null;
    }
    try {
        const base64Url = token.split('.')[1];
        const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
        const jsonPayload = decodeURIComponent(
            atob(base64)
                .split('')
                .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
                .join('')
        );
        return JSON.parse(jsonPayload);
    } catch {
        return null;
    }
}
