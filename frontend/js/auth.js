/**
 * KODAMA AI — Gestión de Autenticación del Panel Administrativo
 */

const KodamaAuth = (() => {
    let currentUser = null;

    async function checkSession() {
        const token = KodamaApi.getToken();
        if (!token) {
            currentUser = null;
            return null;
        }
        try {
            currentUser = await KodamaApi.getMe();
            return currentUser;
        } catch {
            KodamaApi.setToken(null);
            currentUser = null;
            return null;
        }
    }

    async function login(username, password) {
        const authResponse = await KodamaApi.login({ username, password });
        KodamaApi.setToken(authResponse.token);
        currentUser = authResponse.user;
        return currentUser;
    }

    function logout() {
        KodamaApi.setToken(null);
        currentUser = null;
    }

    function getUser() {
        return currentUser;
    }

    function isAdmin() {
        return currentUser?.role === 'ROLE_ADMIN';
    }

    return {
        checkSession,
        login,
        logout,
        getUser,
        isAdmin
    };
})();
