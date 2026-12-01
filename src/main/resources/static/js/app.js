// Lógica principal de la interfaz de IncidenciasCentro

const state = {
    incidents: [],
    users: [],
    lastPostmanEntry: null,
    activePostmanTab: 'body',
    selectedHistoryId: null
};

const VIEW_META = {
    incidents: { title: 'Incidencias', crumb: 'INCIDENCIAS' },
    profile: { title: 'Mi perfil y detalle', crumb: 'PERFIL Y DETALLE' },
    users: { title: 'Usuarios y roles', crumb: 'ADMINISTRACIÓN / USUARIOS' },
    postman: { title: 'Consola API (Postman)', crumb: 'HERRAMIENTAS / POSTMAN' },
    history: { title: 'Historial de peticiones en crudo', crumb: 'HERRAMIENTAS / HISTORIAL' }
};

const POSTMAN_PRESETS = [
    {
        label: 'Registro',
        method: 'POST',
        path: '/auth/register',
        authMode: 'none',
        body: {
            email: 'nuevo@centro.es',
            dni: '12345678Z',
            nombre: 'Lucía',
            apellidos: 'Martín Pérez',
            fechaNacimiento: '2001-05-14',
            password: 'Password123'
        }
    },
    {
        label: 'Login',
        method: 'POST',
        path: '/auth/login',
        authMode: 'none',
        body: {
            email: 'nuevo@centro.es',
            password: 'Password123'
        }
    },
    {
        label: 'Listar incidencias',
        method: 'GET',
        path: '/incidencias',
        authMode: 'session'
    },
    {
        label: 'Incidencia por ID',
        method: 'GET',
        path: '/incidencias/1',
        authMode: 'session'
    },
    {
        label: 'Crear incidencia',
        method: 'POST',
        path: '/incidencias',
        authMode: 'session',
        body: {
            titulo: 'Fallo de red en aula 105',
            descripcion: 'El equipo del profesor no tiene conexión Ethernet desde primera hora.'
        }
    },
    {
        label: 'Cambiar estado',
        method: 'PATCH',
        path: '/incidencias/1/estado',
        authMode: 'session',
        body: { estado: 'EN_PROCESO' }
    },
    {
        label: 'Eliminar incidencia',
        method: 'DELETE',
        path: '/incidencias/1',
        authMode: 'session'
    },
    {
        label: 'Listar usuarios',
        method: 'GET',
        path: '/usuarios',
        authMode: 'session'
    },
    {
        label: 'Cambiar rol',
        method: 'PATCH',
        path: '/usuarios/2/rol',
        authMode: 'session',
        body: { rol: 'ROLE_TECNICO' }
    },
    {
        label: 'Ver detalle usuario',
        method: 'GET',
        path: '/usuarios/1/detalle-usuario',
        authMode: 'session'
    },
    {
        label: 'Guardar detalle',
        method: 'POST',
        path: '/usuarios/1/detalle-usuario',
        authMode: 'session',
        body: {
            calle: 'Avenida de la Constitución',
            numero: '14',
            poblacion: 'Madrid',
            provincia: 'Madrid',
            telefono: '+34612345678',
            codigoPostal: '28001',
            comentarios: 'Edificio principal'
        }
    },
    {
        label: 'Probar 401 (Sin token)',
        method: 'GET',
        path: '/incidencias',
        authMode: 'none'
    },
    {
        label: 'Probar 401 (Token inválido)',
        method: 'GET',
        path: '/incidencias',
        authMode: 'custom',
        customToken: 'token.invalido.firma123'
    }
];

const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => document.querySelectorAll(selector);

function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, (char) => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[char]));
}

function getSessionClaims() {
    const token = getToken();
    return token ? decodeJwtPayload(token) : null;
}

function getCurrentRole() {
    const claims = getSessionClaims();
    return claims?.roles?.[0] || '';
}

function isTecnicoOrAdmin() {
    return ['ROLE_TECNICO', 'ROLE_ADMIN'].includes(getCurrentRole());
}

function isAdmin() {
    return getCurrentRole() === 'ROLE_ADMIN';
}

function formatDateTime(isoString) {
    if (!isoString) return '—';
    const d = new Date(isoString);
    return Number.isNaN(d.getTime()) ? isoString : d.toLocaleString('es-ES');
}

// =========================================================================
// Notificaciones y errores
// =========================================================================

function showFeedback(message, type = 'info') {
    const container = $('#feedback-container');
    const alert = document.createElement('div');
    alert.className = `alert alert-${type}`;
    alert.innerHTML = `
        <span>${escapeHtml(message)}</span>
        <button class="alert-close" aria-label="Cerrar">&times;</button>
    `;
    alert.querySelector('.alert-close').onclick = () => alert.remove();
    container.prepend(alert);

    setTimeout(() => {
        if (alert.isConnected) {
            alert.remove();
        }
    }, 7000);
}

function showInlineError(boxSelector, message) {
    const box = $(boxSelector);
    if (!box) return;
    if (!message) {
        box.classList.add('hidden');
        box.textContent = '';
        return;
    }
    box.textContent = message;
    box.classList.remove('hidden');
}

// =========================================================================
// Navegación y estado de API
// =========================================================================

function autoResizeTextarea(el) {
    if (!el) return;
    el.style.height = 'auto';
    if (el.scrollHeight > 0) {
        el.style.height = `${el.scrollHeight}px`;
    }
}

function setSidebarOpen(isOpen) {
    $('#sidebar').classList.toggle('open', isOpen);
    const backdrop = $('#sidebar-backdrop');
    if (backdrop) {
        backdrop.classList.toggle('hidden', !isOpen);
    }
}

function switchView(viewName) {
    $$('.nav-btn').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.view === viewName);
    });
    $$('.view').forEach(view => {
        view.classList.toggle('hidden', view.id !== `view-${viewName}`);
        view.classList.toggle('active', view.id === `view-${viewName}`);
    });

    const meta = VIEW_META[viewName] || { title: viewName, crumb: viewName.toUpperCase() };
    $('#view-title').textContent = meta.title;
    $('#view-crumb').textContent = meta.crumb;
    setSidebarOpen(false);

    if (viewName === 'profile') {
        renderProfileView();
    } else if (viewName === 'history') {
        renderHistoryList();
    } else if (viewName === 'postman') {
        autoResizeTextarea($('#pm-headers'));
        autoResizeTextarea($('#pm-body'));
    }
}

async function checkApiHealth() {
    const dot = $('#api-dot');
    const text = $('#api-status-text');
    try {
        // Hacemos un fetch directo sin ensuciar el historial de peticiones
        const res = await fetch(`${getApiBaseUrl()}/incidencias`, { method: 'GET' });
        dot.className = 'status-dot online';
        text.textContent = `API conectada (HTTP ${res.status})`;
    } catch {
        dot.className = 'status-dot offline';
        text.textContent = 'API sin conexión';
    }
}

// =========================================================================
// Sesión y autenticación
// =========================================================================

function updateSessionUI() {
    const token = getToken();
    const claims = getSessionClaims();
    const pill = $('#session-pill');

    if (token && claims) {
        const role = getCurrentRole() || 'SIN ROL';
        const displayName = claims.nombre || claims.sub || 'Usuario';
        pill.classList.remove('guest');
        pill.classList.add('authenticated');
        $('#session-name').textContent = `${displayName} (ID #${claims.id ?? '?'})`;
        $('#session-role').textContent = `${role} · ${claims.sub || ''}`;
        $('#btn-open-auth').classList.add('hidden');
        $('#btn-logout').classList.remove('hidden');
        $('#btn-inspect-jwt').classList.remove('hidden');
    } else {
        pill.classList.add('guest');
        pill.classList.remove('authenticated');
        $('#session-name').textContent = 'Sin sesión';
        $('#session-role').textContent = 'Invitado';
        $('#btn-open-auth').classList.remove('hidden');
        $('#btn-logout').classList.add('hidden');
        $('#btn-inspect-jwt').classList.add('hidden');
    }

    renderProfileView();
}

function openAuthModal(tab = 'login') {
    showInlineError('#auth-error-box', '');
    switchAuthTab(tab);
    $('#modal-auth').showModal();
}

function switchAuthTab(tab) {
    $$('[data-auth-tab]').forEach(b => b.classList.toggle('active', b.dataset.authTab === tab));
    $('#form-login').classList.toggle('hidden', tab !== 'login');
    $('#form-register').classList.toggle('hidden', tab !== 'register');
    showInlineError('#auth-error-box', '');
}

async function handleLoginSubmit(e) {
    e.preventDefault();
    showInlineError('#auth-error-box', '');
    const formData = new FormData(e.target);
    const payload = {
        email: String(formData.get('email') || '').trim(),
        password: String(formData.get('password') || '')
    };

    if (!payload.email || !payload.password) {
        showInlineError('#auth-error-box', 'Debes introducir email y contraseña.');
        return;
    }

    try {
        const res = await apiRequest({
            method: 'POST',
            path: '/auth/login',
            body: payload,
            authMode: 'none',
            source: 'UI'
        });
        setToken(res.data.token);
        $('#modal-auth').close();
        e.target.reset();
        updateSessionUI();
        showFeedback('Sesión iniciada correctamente. JWT guardado.', 'success');
        await loadIncidents();
    } catch (err) {
        showInlineError('#auth-error-box', err.message);
    }
}

async function handleRegisterSubmit(e) {
    e.preventDefault();
    showInlineError('#auth-error-box', '');
    const formData = new FormData(e.target);
    const payload = {
        email: String(formData.get('email') || '').trim(),
        dni: String(formData.get('dni') || '').trim().toUpperCase(),
        nombre: String(formData.get('nombre') || '').trim(),
        apellidos: String(formData.get('apellidos') || '').trim(),
        fechaNacimiento: String(formData.get('fechaNacimiento') || '').trim(),
        password: String(formData.get('password') || '')
    };

    if (!payload.email || !payload.dni || !payload.nombre || !payload.apellidos || !payload.fechaNacimiento || !payload.password) {
        showInlineError('#auth-error-box', 'Todos los campos del registro son obligatorios.');
        return;
    }

    try {
        const res = await apiRequest({
            method: 'POST',
            path: '/auth/register',
            body: payload,
            authMode: 'none',
            source: 'UI'
        });
        showFeedback(`Usuario #${res.data.id} (${res.data.email}) registrado con ${res.data.rol}. Ya puedes iniciar sesión.`, 'success');
        $('#login-email').value = payload.email;
        e.target.reset();
        switchAuthTab('login');
    } catch (err) {
        showInlineError('#auth-error-box', err.message);
    }
}

function logout() {
    setToken('');
    state.incidents = [];
    state.users = [];
    $('#lookup-result').classList.add('hidden');
    $('#lookup-result').innerHTML = '';
    updateSessionUI();
    renderIncidents();
    $('#users-container').innerHTML = '<div class="empty-state">Pulsa «Cargar usuarios» para consultar el listado (solo administradores).</div>';
    showFeedback('Sesión cerrada. Se ha eliminado el JWT del navegador.', 'info');
}

function openJwtInspector() {
    const token = getToken();
    if (!token) return;
    $('#jwt-raw-token').value = token;
    const claims = getSessionClaims();
    const formatted = claims ? {
        ...claims,
        iat_legible: claims.iat ? new Date(claims.iat * 1000).toLocaleString('es-ES') : undefined,
        exp_legible: claims.exp ? new Date(claims.exp * 1000).toLocaleString('es-ES') : undefined
    } : { error: 'No se pudo decodificar el payload' };
    $('#jwt-decoded-payload').textContent = JSON.stringify(formatted, null, 2);
    $('#modal-jwt').showModal();
    autoResizeTextarea($('#jwt-raw-token'));
}

// =========================================================================
// Incidencias
// =========================================================================

async function loadIncidents() {
    if (!getToken()) {
        state.incidents = [];
        renderIncidents();
        return;
    }

    try {
        const res = await apiRequest({ method: 'GET', path: '/incidencias', source: 'UI' });
        state.incidents = Array.isArray(res.data) ? res.data : [];
        renderIncidents();
    } catch (err) {
        state.incidents = [];
        $('#incidents-grid').innerHTML = `<div class="empty-state">${escapeHtml(err.message)}</div>`;
        showFeedback(err.message, 'error');
    }
}

function buildIncidentCardHtml(inc) {
    const canChangeState = isTecnicoOrAdmin();
    const canDelete = isAdmin();

    return `
        <article class="card">
            <div class="card-top">
                <span>#${inc.id} · ${formatDateTime(inc.fechaCreacion)}</span>
                <span class="badge badge-${escapeHtml(inc.estado)}">${escapeHtml(inc.estado)}</span>
            </div>
            <h3>${escapeHtml(inc.titulo)}</h3>
            <p class="card-desc">${escapeHtml(inc.descripcion)}</p>
            <div class="card-meta">
                <span>Autor: <strong>${escapeHtml(inc.autorNombre || '—')}</strong> (${escapeHtml(inc.autorEmail || '—')}) · ID #${inc.autorId ?? '?'}</span>
                ${inc.fechaResolucion ? `<span>Resuelta: ${formatDateTime(inc.fechaResolucion)}</span>` : ''}
            </div>
            ${(canChangeState || canDelete) ? `
                <div class="card-actions">
                    ${canChangeState ? `
                        <select class="select-state" data-id="${inc.id}" aria-label="Estado incidencia ${inc.id}">
                            <option value="ABIERTA" ${inc.estado === 'ABIERTA' ? 'selected' : ''}>ABIERTA</option>
                            <option value="EN_PROCESO" ${inc.estado === 'EN_PROCESO' ? 'selected' : ''}>EN_PROCESO</option>
                            <option value="RESUELTA" ${inc.estado === 'RESUELTA' ? 'selected' : ''}>RESUELTA</option>
                        </select>
                        <button class="btn btn-outline btn-xs btn-save-state" data-id="${inc.id}">Actualizar estado</button>
                    ` : ''}
                    ${canDelete ? `
                        <button class="btn btn-danger-outline btn-xs btn-delete-inc" data-id="${inc.id}">Eliminar</button>
                    ` : ''}
                </div>
            ` : ''}
        </article>
    `;
}

function renderIncidents() {
    const grid = $('#incidents-grid');
    if (!getToken()) {
        grid.innerHTML = '<div class="empty-state">Inicia sesión para consultar y crear incidencias.</div>';
        return;
    }

    const search = ($('#incident-search').value || '').trim().toLowerCase();
    const statusFilter = $('#incident-status-filter').value;

    const filtered = state.incidents.filter(inc => {
        const matchesStatus = !statusFilter || inc.estado === statusFilter;
        const matchesSearch = !search ||
            (inc.titulo || '').toLowerCase().includes(search) ||
            (inc.descripcion || '').toLowerCase().includes(search) ||
            (inc.autorNombre || '').toLowerCase().includes(search) ||
            (inc.autorEmail || '').toLowerCase().includes(search) ||
            String(inc.id).includes(search);
        return matchesStatus && matchesSearch;
    });

    if (filtered.length === 0) {
        grid.innerHTML = '<div class="empty-state">No hay incidencias que coincidan con el filtro.</div>';
        return;
    }

    grid.innerHTML = filtered.map(buildIncidentCardHtml).join('');
}

async function handleLookupIncident(e) {
    e.preventDefault();
    const id = $('#lookup-incident-id').value.trim();
    const resultBox = $('#lookup-result');
    if (!id) return;

    const closeLookup = () => {
        resultBox.classList.add('hidden');
        resultBox.innerHTML = '';
    };

    try {
        const res = await apiRequest({
            method: 'GET',
            path: `/incidencias/${encodeURIComponent(id)}`,
            source: 'UI'
        });
        resultBox.classList.remove('hidden');
        resultBox.innerHTML = `
            <div class="panel-header">
                <h2>Resultado de GET /incidencias/${escapeHtml(id)} (HTTP ${res.status})</h2>
                <button class="btn btn-ghost btn-xs" id="btn-close-lookup">Cerrar</button>
            </div>
            ${buildIncidentCardHtml(res.data)}
        `;
        $('#btn-close-lookup').onclick = closeLookup;
        showFeedback(`Incidencia #${id} consultada correctamente (HTTP ${res.status}).`, 'success');
    } catch (err) {
        resultBox.classList.remove('hidden');
        resultBox.innerHTML = `
            <div class="panel-header">
                <h2>Error al consultar GET /incidencias/${escapeHtml(id)}</h2>
                <button class="btn btn-ghost btn-xs" id="btn-close-lookup">Cerrar</button>
            </div>
            <div class="inline-alert" style="margin-bottom:0">${escapeHtml(err.message)}</div>
        `;
        $('#btn-close-lookup').onclick = closeLookup;
        showFeedback(err.message, 'error');
    }
}

async function handleCreateIncident(e) {
    e.preventDefault();
    showInlineError('#incident-error-box', '');
    const formData = new FormData(e.target);
    const payload = {
        titulo: String(formData.get('titulo') || '').trim(),
        descripcion: String(formData.get('descripcion') || '').trim()
    };

    if (payload.titulo.length < 3 || payload.titulo.length > 120) {
        showInlineError('#incident-error-box', 'El título debe tener entre 3 y 120 caracteres.');
        return;
    }
    if (payload.descripcion.length < 10 || payload.descripcion.length > 2000) {
        showInlineError('#incident-error-box', 'La descripción debe tener entre 10 y 2000 caracteres.');
        return;
    }

    try {
        const res = await apiRequest({
            method: 'POST',
            path: '/incidencias',
            body: payload,
            source: 'UI'
        });
        $('#modal-incident').close();
        e.target.reset();
        updateIncidentCharCounters();
        showFeedback(`Incidencia #${res.data.id} creada en estado ${res.data.estado} (HTTP ${res.status}).`, 'success');
        await loadIncidents();
    } catch (err) {
        showInlineError('#incident-error-box', err.message);
    }
}

async function updateIncidentState(id, estado) {
    try {
        const res = await apiRequest({
            method: 'PATCH',
            path: `/incidencias/${id}/estado`,
            body: { estado },
            source: 'UI'
        });
        const resultBox = $('#lookup-result');
        if (!resultBox.classList.contains('hidden') && resultBox.querySelector(`[data-id="${id}"]`)) {
            const oldCard = resultBox.querySelector('.card');
            if (oldCard) {
                oldCard.outerHTML = buildIncidentCardHtml(res.data);
            }
        }
        showFeedback(`Incidencia #${id} actualizada a ${res.data.estado} (HTTP ${res.status}).`, 'success');
        await loadIncidents();
    } catch (err) {
        showFeedback(err.message, 'error');
    }
}

async function deleteIncident(id) {
    if (!confirm(`¿Seguro que deseas eliminar la incidencia #${id}?`)) return;
    try {
        const res = await apiRequest({
            method: 'DELETE',
            path: `/incidencias/${id}`,
            source: 'UI'
        });
        const resultBox = $('#lookup-result');
        if (!resultBox.classList.contains('hidden') && resultBox.querySelector(`[data-id="${id}"]`)) {
            resultBox.classList.add('hidden');
            resultBox.innerHTML = '';
        }
        showFeedback(`Incidencia #${id} eliminada correctamente (HTTP ${res.status}).`, 'success');
        await loadIncidents();
    } catch (err) {
        showFeedback(err.message, 'error');
    }
}

function updateIncidentCharCounters() {
    $('#inc-titulo-count').textContent = `${$('#inc-titulo').value.length} / 120`;
    $('#inc-desc-count').textContent = `${$('#inc-descripcion').value.length} / 2000`;
}

// =========================================================================
// Perfil y Detalle de Usuario
// =========================================================================

function renderProfileView() {
    const claims = getSessionClaims();
    const summaryEl = $('#profile-jwt-summary');
    const roleBadge = $('#profile-role-badge');
    const detailIdInput = $('#detail-user-id');

    if (!claims) {
        roleBadge.textContent = 'SIN SESIÓN';
        summaryEl.innerHTML = '<p class="muted">Inicia sesión para ver tus claims del JWT y gestionar tu detalle de usuario.</p>';
        return;
    }

    const role = claims.roles?.[0] || 'SIN ROL';
    roleBadge.textContent = role;
    if (!detailIdInput.value && claims.id) {
        detailIdInput.value = claims.id;
    }

    summaryEl.innerHTML = `
        <div class="kv-row"><span>ID Usuario</span><strong>#${escapeHtml(claims.id)}</strong></div>
        <div class="kv-row"><span>Nombre</span><strong>${escapeHtml(claims.nombre)}</strong></div>
        <div class="kv-row"><span>Email (sub)</span><strong>${escapeHtml(claims.sub)}</strong></div>
        <div class="kv-row"><span>Rol</span><strong>${escapeHtml(role)}</strong></div>
        <div class="kv-row"><span>Emisor (iss)</span><strong>${escapeHtml(claims.iss)}</strong></div>
        <div class="kv-row"><span>Caducidad (exp)</span><strong>${claims.exp ? new Date(claims.exp * 1000).toLocaleString('es-ES') : '—'}</strong></div>
    `;
}

async function loadUserDetail(userId) {
    const targetId = userId || $('#detail-user-id').value.trim();
    if (!targetId) {
        showFeedback('Indica un ID de usuario para cargar su detalle.', 'error');
        return;
    }

    try {
        const res = await apiRequest({
            method: 'GET',
            path: `/usuarios/${encodeURIComponent(targetId)}/detalle-usuario`,
            source: 'UI'
        });
        const d = res.data;
        $('#det-calle').value = d.calle || '';
        $('#det-numero').value = d.numero || '';
        $('#det-poblacion').value = d.poblacion || '';
        $('#det-provincia').value = d.provincia || '';
        $('#det-telefono').value = d.telefono || '';
        $('#det-cp').value = d.codigoPostal || '';
        $('#det-comentarios').value = d.comentarios || '';
        autoResizeTextarea($('#det-comentarios'));
        showFeedback(`Detalle del usuario #${targetId} cargado (HTTP ${res.status}).`, 'success');
    } catch (err) {
        if (err.status === 404) {
            $('#form-user-detail').reset();
            autoResizeTextarea($('#det-comentarios'));
        }
        showFeedback(err.message, 'error');
    }
}

async function saveUserDetail(e) {
    e.preventDefault();
    const targetId = $('#detail-user-id').value.trim();
    if (!targetId) {
        showFeedback('Indica el ID de usuario antes de guardar el detalle.', 'error');
        return;
    }

    const formData = new FormData(e.target);
    const payload = {
        calle: String(formData.get('calle') || '').trim(),
        numero: String(formData.get('numero') || '').trim(),
        poblacion: String(formData.get('poblacion') || '').trim(),
        provincia: String(formData.get('provincia') || '').trim(),
        telefono: String(formData.get('telefono') || '').trim(),
        codigoPostal: String(formData.get('codigoPostal') || '').trim(),
        comentarios: String(formData.get('comentarios') || '').trim()
    };

    try {
        const res = await apiRequest({
            method: 'POST',
            path: `/usuarios/${encodeURIComponent(targetId)}/detalle-usuario`,
            body: payload,
            source: 'UI'
        });
        showFeedback(`Detalle guardado para el usuario #${res.data.usuarioId} (HTTP ${res.status}).`, 'success');
    } catch (err) {
        showFeedback(err.message, 'error');
    }
}

async function deleteUserDetail() {
    const targetId = $('#detail-user-id').value.trim();
    if (!targetId) {
        showFeedback('Indica el ID de usuario para eliminar su detalle.', 'error');
        return;
    }
    if (!confirm(`¿Eliminar el detalle del usuario #${targetId}?`)) return;

    try {
        const res = await apiRequest({
            method: 'DELETE',
            path: `/usuarios/${encodeURIComponent(targetId)}/detalle-usuario`,
            source: 'UI'
        });
        $('#form-user-detail').reset();
        showFeedback(`Detalle del usuario #${targetId} eliminado (HTTP ${res.status}).`, 'success');
    } catch (err) {
        showFeedback(err.message, 'error');
    }
}

// =========================================================================
// Usuarios y Roles (ADMIN)
// =========================================================================

async function loadUsers() {
    const filter = ($('#user-filter-name').value || '').trim();
    const query = filter ? `?nombre=${encodeURIComponent(filter)}` : '';
    const container = $('#users-container');

    try {
        const res = await apiRequest({
            method: 'GET',
            path: `/usuarios${query}`,
            source: 'UI'
        });
        state.users = Array.isArray(res.data) ? res.data : [];
        if (state.users.length === 0) {
            container.innerHTML = '<div class="empty-state">No se encontraron usuarios.</div>';
            return;
        }

        container.innerHTML = `
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nombre</th>
                            <th>Email</th>
                            <th>DNI</th>
                            <th>Rol</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${state.users.map(u => `
                            <tr>
                                <td>#${u.id}</td>
                                <td>${escapeHtml(u.nombre)} ${escapeHtml(u.apellidos)}</td>
                                <td>${escapeHtml(u.email)}</td>
                                <td><code>${escapeHtml(u.dni)}</code></td>
                                <td>
                                    <select class="select-user-role" data-user-id="${u.id}">
                                        <option value="ROLE_USER" ${u.rol === 'ROLE_USER' ? 'selected' : ''}>ROLE_USER</option>
                                        <option value="ROLE_TECNICO" ${u.rol === 'ROLE_TECNICO' ? 'selected' : ''}>ROLE_TECNICO</option>
                                        <option value="ROLE_ADMIN" ${u.rol === 'ROLE_ADMIN' ? 'selected' : ''}>ROLE_ADMIN</option>
                                    </select>
                                </td>
                                <td>
                                    <div class="table-actions">
                                        <button class="btn btn-primary btn-xs btn-save-role" data-user-id="${u.id}">Guardar rol</button>
                                        <button class="btn btn-outline btn-xs btn-view-user-detail" data-user-id="${u.id}">Detalle</button>
                                    </div>
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        `;
        showFeedback(`Cargados ${state.users.length} usuarios (HTTP ${res.status}).`, 'success');
    } catch (err) {
        container.innerHTML = `<div class="inline-alert" style="margin-bottom:0">${escapeHtml(err.message)}</div>`;
        showFeedback(err.message, 'error');
    }
}

async function updateUserRole(userId, rol) {
    try {
        const res = await apiRequest({
            method: 'PATCH',
            path: `/usuarios/${userId}/rol`,
            body: { rol },
            source: 'UI'
        });
        showFeedback(`Rol del usuario #${userId} actualizado a ${res.data.rol} (HTTP ${res.status}). Si tenía sesión abierta, conservará su rol anterior en el JWT hasta volver a hacer login.`, 'success');
        await loadUsers();
    } catch (err) {
        showFeedback(err.message, 'error');
    }
}

// =========================================================================
// Consola Postman
// =========================================================================

function renderPostmanPresets() {
    const container = $('#postman-presets');
    container.innerHTML = POSTMAN_PRESETS.map((p, idx) => `
        <button class="preset-btn" data-preset-idx="${idx}">
            <span class="method-pill m-${p.method}">${p.method}</span>
            <span>${escapeHtml(p.label)}</span>
        </button>
    `).join('');
}

function applyPostmanPreset(preset) {
    $('#pm-method').value = preset.method;
    $('#pm-path').value = preset.path;
    $('#pm-auth-mode').value = preset.authMode || 'session';
    $('#pm-custom-token').classList.toggle('hidden', $('#pm-auth-mode').value !== 'custom');
    $('#pm-custom-token').value = preset.customToken || '';
    $('#pm-body').value = preset.body ? JSON.stringify(preset.body, null, 2) : '';
    autoResizeTextarea($('#pm-body'));
}

function renderPostmanResponse() {
    const entry = state.lastPostmanEntry;
    const output = $('#pm-res-output');
    const meta = $('#pm-res-meta');

    if (!entry) {
        meta.innerHTML = '<span class="badge badge-neutral">Sin enviar</span>';
        output.textContent = 'Envía una petición para ver la respuesta completa de la API.';
        return;
    }

    const badgeClass = entry.ok ? 'badge-ok' : 'badge-err';
    meta.innerHTML = `
        <span class="badge ${badgeClass}">HTTP ${entry.status || 'ERR'} ${escapeHtml(entry.statusText)}</span>
        <span class="badge badge-neutral">${entry.durationMs} ms</span>
    `;

    if (state.activePostmanTab === 'body') {
        output.textContent = entry.responseBody || '(sin cuerpo)';
    } else if (state.activePostmanTab === 'raw-req') {
        output.textContent = entry.rawRequest;
    } else if (state.activePostmanTab === 'raw-res') {
        output.textContent = entry.rawResponse;
    } else if (state.activePostmanTab === 'headers') {
        output.textContent = JSON.stringify(entry.responseHeaders, null, 2);
    }
}

async function sendPostmanRequest() {
    const method = $('#pm-method').value;
    const path = $('#pm-path').value.trim();
    const authMode = $('#pm-auth-mode').value;
    const customToken = $('#pm-custom-token').value;
    const headersText = $('#pm-headers').value.trim();
    const bodyText = $('#pm-body').value.trim();

    if (!path) {
        showFeedback('Introduce una ruta para la petición (por ejemplo /incidencias).', 'error');
        return;
    }

    let extraHeaders = {};
    if (headersText) {
        try {
            extraHeaders = JSON.parse(headersText);
        } catch {
            showFeedback('Las cabeceras adicionales deben ser un JSON válido.', 'error');
            return;
        }
    }

    let bodyToSend = undefined;
    if (bodyText && method !== 'GET' && method !== 'HEAD') {
        try {
            // Validamos JSON pero conservamos formato limpio
            bodyToSend = JSON.parse(bodyText);
        } catch {
            // Si el usuario quiere enviar texto crudo/malformado para probar 400, lo permitimos
            bodyToSend = bodyText;
        }
    }

    const result = await apiRequest({
        method,
        path,
        body: bodyToSend,
        authMode,
        customToken,
        extraHeaders,
        source: 'Postman',
        throwOnError: false
    });

    state.lastPostmanEntry = result.entry;
    renderPostmanResponse();

    if (result.ok) {
        showFeedback(`Postman: ${method} ${path} completado con HTTP ${result.status} (${result.entry.durationMs} ms).`, 'success');
        if (path.startsWith('/incidencias') && method !== 'GET') {
            loadIncidents();
        }
    } else {
        showFeedback(`Postman: ${result.error.message}`, 'error');
    }
}

// =========================================================================
// Historial de Peticiones en Crudo
// =========================================================================

function updateHistoryCount() {
    $('#history-count').textContent = String(getRequestHistory().length);
}

function renderHistoryList() {
    const listEl = $('#history-list');
    const query = ($('#history-filter').value || '').trim().toLowerCase();
    const sourceFilter = $('#history-source-filter').value;

    const all = getRequestHistory();
    updateHistoryCount();

    const filtered = all.filter(item => {
        const matchSource = !sourceFilter || item.source === sourceFilter;
        const matchQuery = !query ||
            item.path.toLowerCase().includes(query) ||
            item.method.toLowerCase().includes(query) ||
            String(item.status).includes(query);
        return matchSource && matchQuery;
    });

    if (filtered.length === 0) {
        listEl.innerHTML = '<div class="empty-state">No hay peticiones registradas con ese filtro.</div>';
        return;
    }

    listEl.innerHTML = filtered.map(item => `
        <div class="history-item ${state.selectedHistoryId === item.id ? 'active' : ''}" data-history-id="${item.id}">
            <div class="history-item-top">
                <span class="method-pill m-${item.method}">${item.method}</span>
                <span class="history-path" title="${escapeHtml(item.path)}">${escapeHtml(item.path)}</span>
                <span class="badge ${item.ok ? 'badge-ok' : 'badge-err'}">${item.status || 'ERR'}</span>
            </div>
            <div class="history-item-meta">
                <span>${escapeHtml(item.source)} · ${item.timestamp}</span>
                <span>${item.durationMs} ms</span>
            </div>
        </div>
    `).join('');
}

function renderHistoryDetail(id) {
    const entry = getRequestHistory().find(x => x.id === id);
    const detailEl = $('#history-detail-content');
    const actionsEl = $('#history-detail-actions');

    if (!entry) {
        actionsEl.innerHTML = '';
        detailEl.innerHTML = '<p class="muted">Selecciona una petición del historial para ver la petición y respuesta HTTP en crudo.</p>';
        return;
    }

    state.selectedHistoryId = id;
    renderHistoryList();

    actionsEl.innerHTML = `
        <button class="btn btn-outline btn-xs" id="btn-load-in-postman">Abrir en Postman</button>
    `;

    $('#btn-load-in-postman').onclick = () => {
        $('#pm-method').value = entry.method;
        $('#pm-path').value = entry.path;
        $('#pm-body').value = entry.requestBody || '';
        $('#pm-auth-mode').value = entry.requestHeaders?.Authorization ? 'session' : 'none';
        $('#pm-custom-token').classList.add('hidden');
        state.lastPostmanEntry = entry;
        renderPostmanResponse();
        switchView('postman');
        autoResizeTextarea($('#pm-body'));
    };

    detailEl.innerHTML = `
        <div class="inline-actions">
            <span class="badge ${entry.ok ? 'badge-ok' : 'badge-err'}">HTTP ${entry.status || 'ERR'} ${escapeHtml(entry.statusText)}</span>
            <span class="badge badge-neutral">${escapeHtml(entry.source)}</span>
            <span class="badge badge-neutral">${entry.durationMs} ms</span>
            <span class="muted small-note">${entry.timestamp}</span>
        </div>
        <div>
            <p class="raw-block-title">Petición HTTP en crudo</p>
            <pre class="code-output">${escapeHtml(entry.rawRequest)}</pre>
        </div>
        <div>
            <p class="raw-block-title">Respuesta HTTP en crudo</p>
            <pre class="code-output">${escapeHtml(entry.rawResponse)}</pre>
        </div>
    `;
}

// =========================================================================
// Inicialización y Eventos
// =========================================================================

function bindEvents() {
    // Navegación
    $$('.nav-btn').forEach(btn => {
        btn.addEventListener('click', () => switchView(btn.dataset.view));
    });
    $('#mobile-menu-btn').addEventListener('click', () => {
        setSidebarOpen(!$('#sidebar').classList.contains('open'));
    });
    $('#sidebar-backdrop')?.addEventListener('click', () => {
        setSidebarOpen(false);
    });

    // Auto-ajuste de textareas
    $$('textarea').forEach(ta => {
        ta.addEventListener('input', () => autoResizeTextarea(ta));
        autoResizeTextarea(ta);
    });

    // URL Base API
    $('#api-base-url').value = getApiBaseUrl();
    $('#save-base-url').addEventListener('click', () => {
        const updated = setApiBaseUrl($('#api-base-url').value);
        $('#api-base-url').value = updated;
        showFeedback(`URL base de la API actualizada a ${updated}`, 'info');
        checkApiHealth();
    });

    // Modales
    $$('[data-close-modal]').forEach(btn => {
        btn.addEventListener('click', () => {
            document.getElementById(btn.dataset.closeModal)?.close();
        });
    });

    // Auth
    $('#btn-open-auth').addEventListener('click', () => openAuthModal('login'));
    $('#btn-logout').addEventListener('click', logout);
    $('#btn-inspect-jwt').addEventListener('click', openJwtInspector);
    $('#btn-copy-jwt').addEventListener('click', async () => {
        try {
            await navigator.clipboard.writeText(getToken());
            showFeedback('Token JWT copiado al portapapeles.', 'success');
        } catch {
            showFeedback('No se pudo copiar automáticamente; selecciónalo en el cuadro.', 'info');
        }
    });
    $$('[data-auth-tab]').forEach(tab => {
        tab.addEventListener('click', () => switchAuthTab(tab.dataset.authTab));
    });
    $('#form-login').addEventListener('submit', handleLoginSubmit);
    $('#form-register').addEventListener('submit', handleRegisterSubmit);

    // Incidencias
    $('#btn-reload-incidents').addEventListener('click', loadIncidents);
    $('#incident-search').addEventListener('input', renderIncidents);
    $('#incident-status-filter').addEventListener('change', renderIncidents);
    $('#form-lookup-incident').addEventListener('submit', handleLookupIncident);

    $('#btn-new-incident').addEventListener('click', () => {
        showInlineError('#incident-error-box', '');
        updateIncidentCharCounters();
        $('#modal-incident').showModal();
        autoResizeTextarea($('#inc-descripcion'));
    });
    $('#inc-titulo').addEventListener('input', updateIncidentCharCounters);
    $('#inc-descripcion').addEventListener('input', updateIncidentCharCounters);
    $('#form-new-incident').addEventListener('submit', handleCreateIncident);

    // Delegación de eventos en tarjetas de incidencias (listado y consulta por ID)
    $('#view-incidents').addEventListener('click', (e) => {
        const saveBtn = e.target.closest('.btn-save-state');
        if (saveBtn) {
            const id = saveBtn.dataset.id;
            const select = saveBtn.closest('.card-actions')?.querySelector('.select-state');
            if (select) updateIncidentState(id, select.value);
            return;
        }
        const delBtn = e.target.closest('.btn-delete-inc');
        if (delBtn) {
            deleteIncident(delBtn.dataset.id);
        }
    });

    // Perfil y detalle
    $('#btn-load-detail').addEventListener('click', () => loadUserDetail());
    $('#btn-delete-detail').addEventListener('click', deleteUserDetail);
    $('#form-user-detail').addEventListener('submit', saveUserDetail);

    // Usuarios y roles
    $('#btn-load-users').addEventListener('click', loadUsers);
    $('#users-container').addEventListener('click', (e) => {
        const saveRoleBtn = e.target.closest('.btn-save-role');
        if (saveRoleBtn) {
            const userId = saveRoleBtn.dataset.userId;
            const select = $(`.select-user-role[data-user-id="${userId}"]`);
            if (select) updateUserRole(userId, select.value);
            return;
        }
        const detailBtn = e.target.closest('.btn-view-user-detail');
        if (detailBtn) {
            const userId = detailBtn.dataset.userId;
            $('#detail-user-id').value = userId;
            switchView('profile');
            loadUserDetail(userId);
        }
    });

    // Postman
    renderPostmanPresets();
    $('#postman-presets').addEventListener('click', (e) => {
        const btn = e.target.closest('.preset-btn');
        if (!btn) return;
        const preset = POSTMAN_PRESETS[Number(btn.dataset.presetIdx)];
        if (preset) applyPostmanPreset(preset);
    });
    $('#pm-auth-mode').addEventListener('change', (e) => {
        $('#pm-custom-token').classList.toggle('hidden', e.target.value !== 'custom');
    });
    $('#pm-format-json').addEventListener('click', () => {
        const raw = $('#pm-body').value.trim();
        if (!raw) return;
        try {
            $('#pm-body').value = JSON.stringify(JSON.parse(raw), null, 2);
            autoResizeTextarea($('#pm-body'));
        } catch {
            showFeedback('El cuerpo no es un JSON válido para formatear.', 'error');
        }
    });
    $('#pm-send').addEventListener('click', sendPostmanRequest);
    $$('[data-pm-tab]').forEach(tab => {
        tab.addEventListener('click', () => {
            $$('[data-pm-tab]').forEach(t => t.classList.remove('active'));
            tab.classList.add('active');
            state.activePostmanTab = tab.dataset.pmTab;
            renderPostmanResponse();
        });
    });

    // Historial
    $('#history-filter').addEventListener('input', renderHistoryList);
    $('#history-source-filter').addEventListener('change', renderHistoryList);
    $('#btn-clear-history').addEventListener('click', () => {
        clearRequestHistory();
        state.selectedHistoryId = null;
        renderHistoryList();
        renderHistoryDetail(null);
        showFeedback('Historial de peticiones limpiado.', 'info');
    });
    $('#history-list').addEventListener('click', (e) => {
        const item = e.target.closest('.history-item');
        if (item) renderHistoryDetail(item.dataset.historyId);
    });
    window.addEventListener('api-history-updated', () => {
        updateHistoryCount();
        renderHistoryList();
    });
}

document.addEventListener('DOMContentLoaded', () => {
    bindEvents();
    updateSessionUI();
    updateHistoryCount();
    renderHistoryList();
    checkApiHealth();
    if (getToken()) {
        loadIncidents();
    }
});
