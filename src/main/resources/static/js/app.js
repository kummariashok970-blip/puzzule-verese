/**
 * PuzzleVerse client-side utilities for CSRF headers and demo quick-login.
 */
window.PuzzleVerse = {
    getCsrfHeaders: function () {
        const tokenMeta = document.querySelector('meta[name="_csrf"]');
        const headerMeta = document.querySelector('meta[name="_csrf_header"]');
        const headers = { 'Content-Type': 'application/json' };
        if (tokenMeta && headerMeta) {
            headers[headerMeta.getAttribute('content')] = tokenMeta.getAttribute('content');
        }
        return headers;
    },

    fillDemoLogin: function (username, password) {
        const userInput = document.getElementById('username');
        const passInput = document.getElementById('password');
        if (userInput && passInput) {
            userInput.value = username;
            passInput.value = password;
        }
    }
};
