const api = {
    async request(url, options = {}) {
        const config = {
            credentials: 'same-origin',
            headers: {
                'Content-Type': 'application/json',
                ...(options.headers || {})
            },
            ...options
        };

        const response = await fetch(url, config);

        if (response.status === 401 && !url.startsWith('/api/auth/login')) {
            if (!window.location.pathname.endsWith('/login.html') &&
                !window.location.pathname.endsWith('/register.html')) {
                window.location.href = '/login.html';
            }
            throw new Error('Authentication required');
        }

        if (response.status === 204) {
            return null;
        }

        const contentType = response.headers.get('content-type') || '';
        const data = contentType.includes('application/json')
            ? await response.json()
            : await response.text();

        if (!response.ok) {
            const message = (data && data.message) ? data.message : `Request failed (${response.status})`;
            const err = new Error(message);
            err.status = response.status;
            err.fieldErrors = data && data.fieldErrors ? data.fieldErrors : null;
            throw err;
        }

        return data;
    },

    get(url) {
        return this.request(url, { method: 'GET' });
    },

    post(url, body) {
        return this.request(url, { method: 'POST', body: JSON.stringify(body || {}) });
    },

    put(url, body) {
        return this.request(url, { method: 'PUT', body: JSON.stringify(body || {}) });
    },

    patch(url, body) {
        return this.request(url, { method: 'PATCH', body: JSON.stringify(body || {}) });
    },

    del(url) {
        return this.request(url, { method: 'DELETE' });
    }
};
