/**
 * KODAMA AI — Cliente HTTP REST (Fetch API)
 * Centraliza comunicación con el backend Spring Boot y manejo estructurado de errores.
 */

const KodamaApi = (() => {
    const TOKEN_KEY = 'kodama_admin_token';

    function resolveBaseUrl() {
        if (window.KODAMA_API_BASE) {
            return window.KODAMA_API_BASE.replace(/\/+$/, '');
        }
        const { protocol, hostname, port } = window.location;
        if (protocol === 'file:') {
            return 'http://localhost:8080';
        }
        // En desarrollo local con Live Server / Python http.server apuntamos al backend en :8080
        const devFrontendPorts = ['5500', '5501', '8000', '5173', '4173'];
        if ((hostname === 'localhost' || hostname === '127.0.0.1') && devFrontendPorts.includes(port)) {
            return 'http://localhost:8080';
        }
        // En despliegue Docker/Nginx o mismo origen, usamos rutas relativas /api/...
        return '';
    }

    const BASE_URL = resolveBaseUrl();

    function getToken() {
        return sessionStorage.getItem(TOKEN_KEY) || localStorage.getItem(TOKEN_KEY);
    }

    function setToken(token) {
        if (token) {
            sessionStorage.setItem(TOKEN_KEY, token);
        } else {
            sessionStorage.removeItem(TOKEN_KEY);
            localStorage.removeItem(TOKEN_KEY);
        }
    }

    async function request(path, options = {}) {
        const {
            method = 'GET',
            body = null,
            auth = false
        } = options;

        const headers = {
            'Accept': 'application/json'
        };

        if (body !== null) {
            headers['Content-Type'] = 'application/json';
        }

        if (auth) {
            const token = getToken();
            if (token) {
                headers['Authorization'] = `Bearer ${token}`;
            }
        }

        const response = await fetch(`${BASE_URL}${path}`, {
            method,
            headers,
            body: body !== null ? JSON.stringify(body) : null
        });

        if (response.status === 204) {
            return null;
        }

        let data = null;
        const contentType = response.headers.get('content-type') || '';
        if (contentType.includes('application/json')) {
            data = await response.json().catch(() => null);
        }

        if (!response.ok) {
            const err = new Error(data?.message || `Error de servidor (${response.status})`);
            err.status = response.status;
            err.fieldErrors = data?.fieldErrors || null;
            err.payload = data;
            throw err;
        }

        return data;
    }

    function formatErrorMessage(err) {
        if (err?.fieldErrors) {
            const details = Object.values(err.fieldErrors).join(' ');
            if (details) return details;
        }
        return err?.message || 'No fue posible completar la solicitud. Verifica tu conexión.';
    }

    return {
        BASE_URL,
        getToken,
        setToken,
        formatErrorMessage,

        // Sistema y públicos
        getHealth: () => request('/api/health'),
        getPublicFaqs: () => request('/api/faqs'),
        getPublicSchoolInfo: () => request('/api/school/info'),
        getPublicPrograms: () => request('/api/programs'),

        // Chatbot
        sendChatMessage: (payload) => request('/api/chat/message', { method: 'POST', body: payload }),
        getConversation: (id) => request(`/api/chat/conversations/${id}`),
        getConversationMessages: (id) => request(`/api/chat/conversations/${id}/messages`),
        createLead: (payload) => request('/api/leads', { method: 'POST', body: payload }),
        createContactRequest: (payload) => request('/api/chat/contact-requests', { method: 'POST', body: payload }),

        // Autenticación
        login: (credentials) => request('/api/auth/login', { method: 'POST', body: credentials }),
        getMe: () => request('/api/auth/me', { auth: true }),

        // Panel administrativo
        getDashboard: () => request('/api/admin/dashboard', { auth: true }),

        getAdminConversations: (status = '') =>
            request(`/api/admin/conversations${status ? `?status=${encodeURIComponent(status)}` : ''}`, { auth: true }),
        getAdminConversationDetail: (id) => request(`/api/admin/conversations/${id}`, { auth: true }),
        updateConversationStatus: (id, payload) =>
            request(`/api/admin/conversations/${id}/status`, { method: 'PUT', body: payload, auth: true }),

        getAdminLeads: (status = '') =>
            request(`/api/admin/leads${status ? `?status=${encodeURIComponent(status)}` : ''}`, { auth: true }),
        updateLead: (id, payload) => request(`/api/admin/leads/${id}`, { method: 'PUT', body: payload, auth: true }),
        deleteLead: (id) => request(`/api/admin/leads/${id}`, { method: 'DELETE', auth: true }),

        getAdminContactRequests: (status = '') =>
            request(`/api/admin/contact-requests${status ? `?status=${encodeURIComponent(status)}` : ''}`, { auth: true }),
        updateContactRequest: (id, payload) =>
            request(`/api/admin/contact-requests/${id}`, { method: 'PUT', body: payload, auth: true }),

        getAdminFaqs: () => request('/api/admin/faqs', { auth: true }),
        createFaq: (payload) => request('/api/admin/faqs', { method: 'POST', body: payload, auth: true }),
        updateFaq: (id, payload) => request(`/api/admin/faqs/${id}`, { method: 'PUT', body: payload, auth: true }),
        deleteFaq: (id) => request(`/api/admin/faqs/${id}`, { method: 'DELETE', auth: true }),

        getAdminSchoolInfo: () => request('/api/admin/school/info', { auth: true }),
        upsertSchoolInfo: (payload) => request('/api/admin/school/info', { method: 'PUT', body: payload, auth: true }),

        getAdminPrograms: () => request('/api/admin/programs', { auth: true }),
        createProgram: (payload) => request('/api/admin/programs', { method: 'POST', body: payload, auth: true }),
        updateProgram: (id, payload) => request(`/api/admin/programs/${id}`, { method: 'PUT', body: payload, auth: true }),
        deleteProgram: (id) => request(`/api/admin/programs/${id}`, { method: 'DELETE', auth: true }),

        createSchedule: (programId, payload) =>
            request(`/api/admin/programs/${programId}/schedules`, { method: 'POST', body: payload, auth: true }),
        updateSchedule: (id, payload) => request(`/api/admin/schedules/${id}`, { method: 'PUT', body: payload, auth: true }),
        deleteSchedule: (id) => request(`/api/admin/schedules/${id}`, { method: 'DELETE', auth: true }),

        getAdminKnowledge: () => request('/api/admin/knowledge', { auth: true }),
        createKnowledge: (payload) => request('/api/admin/knowledge', { method: 'POST', body: payload, auth: true }),
        updateKnowledge: (id, payload) => request(`/api/admin/knowledge/${id}`, { method: 'PUT', body: payload, auth: true }),
        deleteKnowledge: (id) => request(`/api/admin/knowledge/${id}`, { method: 'DELETE', auth: true })
    };
})();
