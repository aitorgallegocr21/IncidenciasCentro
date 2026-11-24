// Cliente HTTP centralizado con registro de peticiones y respuestas en crudo

function getRequestHistory() {
    try {
        return JSON.parse(localStorage.getItem(STORAGE_KEYS.HISTORY) || '[]');
    } catch {
        return [];
    }
}

function saveHistoryEntry(entry) {
    const list = getRequestHistory();
    list.unshift(entry);
    localStorage.setItem(STORAGE_KEYS.HISTORY, JSON.stringify(list.slice(0, MAX_HISTORY_ITEMS)));
    window.dispatchEvent(new CustomEvent('api-history-updated'));
}

function clearRequestHistory() {
    localStorage.removeItem(STORAGE_KEYS.HISTORY);
    window.dispatchEvent(new CustomEvent('api-history-updated'));
}

function buildRawRequestString(method, fullUrl, headers, bodyString) {
    let urlObj;
    let pathAndQuery = fullUrl;
    let host = 'localhost:8080';
    try {
        urlObj = new URL(fullUrl);
        pathAndQuery = urlObj.pathname + urlObj.search;
        host = urlObj.host;
    } catch {
        // Fallback si la URL es relativa
    }

    const lines = [`${method} ${pathAndQuery} HTTP/1.1`, `Host: ${host}`];
    Object.entries(headers || {}).forEach(([k, v]) => {
        lines.push(`${k}: ${v}`);
    });
    if (bodyString) {
        lines.push('');
        lines.push(bodyString);
    }
    return lines.join('\n');
}

function buildRawResponseString(status, statusText, headersObj, rawBody) {
    const lines = [`HTTP/1.1 ${status} ${statusText || ''}`.trim()];
    Object.entries(headersObj || {}).forEach(([k, v]) => {
        lines.push(`${k}: ${v}`);
    });
    lines.push('');
    lines.push(rawBody ? rawBody : '(sin cuerpo)');
    return lines.join('\n');
}

function formatHttpErrorMessage(status, data, rawText) {
    if (data && typeof data === 'object' && data.message) {
        return `HTTP ${status}: ${data.message}`;
    }
    if (status === 401) {
        return 'HTTP 401 Unauthorized: No autenticado (falta el token JWT, es inválido o ha caducado).';
    }
    if (status === 403) {
        return 'HTTP 403 Forbidden: No tienes permisos suficientes para realizar esta operación o acceder a este recurso.';
    }
    if (status === 404) {
        return 'HTTP 404 Not Found: El recurso solicitado no existe.';
    }
    if (rawText && rawText.trim()) {
        return `HTTP ${status}: ${rawText.trim()}`;
    }
    return `HTTP ${status}: Error en la petición.`;
}

/**
 * Ejecuta una petición HTTP contra la API y registra la traza completa en crudo.
 * options:
 *  - method: GET | POST | PATCH | PUT | DELETE
 *  - path: ruta relativa (ej. '/incidencias')
 *  - body: objeto JS o string JSON ya serializado
 *  - authMode: 'session' | 'none' | 'custom'
 *  - customToken: string (si authMode === 'custom')
 *  - extraHeaders: objeto { clave: valor }
 *  - source: 'UI' | 'Postman'
 *  - throwOnError: boolean (por defecto true)
 */
async function apiRequest(options) {
    const {
        method = 'GET',
        path = '/',
        body = undefined,
        authMode = 'session',
        customToken = '',
        extraHeaders = {},
        source = 'UI',
        throwOnError = true
    } = options;

    const cleanPath = path.startsWith('/') ? path : `/${path}`;
    const fullUrl = `${getApiBaseUrl()}${cleanPath}`;

    const headers = {
        Accept: 'application/json',
        ...extraHeaders
    };

    if (authMode === 'session') {
        const token = getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
    } else if (authMode === 'custom' && customToken.trim()) {
        headers['Authorization'] = customToken.trim().startsWith('Bearer ')
            ? customToken.trim()
            : `Bearer ${customToken.trim()}`;
    }

    let bodyString = '';
    if (body !== undefined && body !== null && method !== 'GET' && method !== 'HEAD') {
        bodyString = typeof body === 'string' ? body : JSON.stringify(body, null, 2);
        if (!headers['Content-Type']) {
            headers['Content-Type'] = 'application/json';
        }
    }

    const rawRequest = buildRawRequestString(method, fullUrl, headers, bodyString);
    const start = performance.now();

    try {
        const response = await fetch(fullUrl, {
            method,
            headers,
            body: bodyString || undefined
        });

        const durationMs = Math.round(performance.now() - start);
        const rawBodyText = await response.text();
        let parsedData = null;

        if (rawBodyText) {
            try {
                parsedData = JSON.parse(rawBodyText);
            } catch {
                parsedData = rawBodyText;
            }
        }

        const responseHeaders = {};
        response.headers.forEach((value, key) => {
            responseHeaders[key] = value;
        });

        const formattedBody = parsedData && typeof parsedData === 'object'
            ? JSON.stringify(parsedData, null, 2)
            : (rawBodyText || '');

        const rawResponse = buildRawResponseString(
            response.status,
            response.statusText,
            responseHeaders,
            formattedBody
        );

        const entry = {
            id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
            timestamp: new Date().toLocaleTimeString('es-ES', { hour12: false }),
            source,
            method,
            path: cleanPath,
            fullUrl,
            requestHeaders: headers,
            requestBody: bodyString,
            rawRequest,
            status: response.status,
            statusText: response.statusText || '',
            ok: response.ok,
            responseHeaders,
            responseBody: formattedBody,
            rawResponse,
            durationMs
        };

        saveHistoryEntry(entry);

        if (!response.ok) {
            const errMsg = formatHttpErrorMessage(response.status, parsedData, rawBodyText);
            const error = new Error(errMsg);
            error.status = response.status;
            error.data = parsedData;
            error.historyEntry = entry;
            if (throwOnError) {
                throw error;
            }
            return { ok: false, status: response.status, data: parsedData, entry, error };
        }

        return { ok: true, status: response.status, data: parsedData, entry };
    } catch (err) {
        if (err.historyEntry) {
            throw err;
        }
        const durationMs = Math.round(performance.now() - start);
        const networkMsg = `Error de red al conectar con ${fullUrl}: ${err.message}`;
        const entry = {
            id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
            timestamp: new Date().toLocaleTimeString('es-ES', { hour12: false }),
            source,
            method,
            path: cleanPath,
            fullUrl,
            requestHeaders: headers,
            requestBody: bodyString,
            rawRequest,
            status: 0,
            statusText: 'NETWORK_ERROR',
            ok: false,
            responseHeaders: {},
            responseBody: networkMsg,
            rawResponse: `NETWORK ERROR\n\n${networkMsg}`,
            durationMs
        };
        saveHistoryEntry(entry);

        const error = new Error(networkMsg);
        error.status = 0;
        error.historyEntry = entry;
        if (throwOnError) {
            throw error;
        }
        return { ok: false, status: 0, data: null, entry, error };
    }
}
