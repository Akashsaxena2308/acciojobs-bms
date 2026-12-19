"use strict";

const loginForm = document.getElementById("login-form");
const loginMessage = document.getElementById("login-message");
const loginButton = loginForm.querySelector("button");
const loginParams = new URLSearchParams(window.location.search);
const returnTo = loginParams.get("next");

if (returnTo) {
    document.getElementById("login-register").href = "./register.html?" + new URLSearchParams({ next: returnTo });
}
if (loginParams.get("registered") === "1") {
    loginMessage.textContent = "Account created. Sign in to continue.";
}

function afterLogin() {
    if (returnTo?.startsWith("/cinema/")) {
        const destination = new URL(returnTo, window.location.href);
        const cinema = new URL("./", window.location.href);
        const allowed = ["index.html", "bookings.html", "booking.html", "setup.html"];
        const relativePage = destination.pathname.slice(cinema.pathname.length);
        if (destination.origin === cinema.origin && destination.pathname.startsWith(cinema.pathname)
                && allowed.includes(relativePage)) {
            return destination.href;
        }
    }
    return "./bookings.html";
}

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const fields = new FormData(loginForm);
    loginButton.disabled = true;
    loginMessage.textContent = "Signing in…";
    try {
        const login = await BookingApi.request("/bms/auth/login", {
            email: fields.get("email").trim(),
            password: fields.get("password")
        });
        sessionStorage.setItem("bms-access-token", login.accessToken);
        window.location.assign(afterLogin());
    } catch (error) {
        loginMessage.textContent = error.status === 401 || error.status === 400
            ? "Check your email and password and try again."
            : "Unable to sign in right now. Try again.";
    } finally {
        loginButton.disabled = false;
    }
});