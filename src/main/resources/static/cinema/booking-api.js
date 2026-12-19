"use strict";

const BookingApi = {
    async request(path, body, method = body === undefined ? "GET" : "POST") {
        const headers = {};
        const publicRequest = method === "POST" && (path === "/bms/auth/login" || path === "/bms/customer");
        const token = publicRequest ? null : this.token();
        if (token) headers.Authorization = "Bearer " + token;

        const options = { method, headers };
        if (body !== undefined) {
            headers["Content-Type"] = "application/json";
            options.body = JSON.stringify(body);
        }

        const response = await fetch(path, options);
        const result = await response.json().catch(() => null);
        if (!response.ok) {
            if (response.status === 401 && token && token === this.token()) {
                this.clearSession();
            }
            let message = result?.message || result?.detail || "Request failed (" + response.status + ").";
            if (response.status === 403) message = "Your account is not allowed to perform this action.";
            if (response.status === 401 && path !== "/bms/auth/login") message = "Sign in to continue.";
            const error = new Error(message);
            error.status = response.status;
            throw error;
        }
        return result;
    },
    token() {
        return sessionStorage.getItem("bms-access-token");
    },
    isAdmin() {
        const part = this.token()?.split(".")[1];
        if (!part) return false;
        try {
            const claims = JSON.parse(atob(part.replace(/-/g, "+").replace(/_/g, "/")));
            return Array.isArray(claims.roles) && claims.roles.includes("ADMIN");
        } catch {
            return false;
        }
    },
    clearSession() {
        sessionStorage.removeItem("bms-access-token");
        this.updateNavigation();
    },
    updateNavigation() {
        const signIn = document.getElementById("nav-sign-in");
        if (signIn) signIn.hidden = Boolean(this.token());
        const register = document.getElementById("nav-register");
        if (register) register.hidden = Boolean(this.token());
        const signOut = document.getElementById("nav-sign-out");
        if (signOut) signOut.hidden = !this.token();
        const setup = document.querySelector('nav a[href="./setup.html"]');
        if (setup) setup.hidden = !this.isAdmin();
    },
    href(ref) {
        return "./booking.html?" + new URLSearchParams({ ref }).toString();
    },
    signInHref() {
        const current = window.location.pathname + window.location.search;
        return "./login.html?" + new URLSearchParams({ next: current }).toString();
    },
    showSignIn(message, text = "Sign in to continue.") {
        message.textContent = text + " ";
        const link = document.createElement("a");
        link.href = this.signInHref();
        link.textContent = "Sign in";
        message.append(link);
    }
};

const signOutLink = document.getElementById("nav-sign-out");
if (signOutLink) {
    signOutLink.addEventListener("click", () => BookingApi.clearSession());
}
window.addEventListener("pageshow", () => BookingApi.updateNavigation());
BookingApi.updateNavigation();