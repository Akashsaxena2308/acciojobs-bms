"use strict";

const registerForm = document.getElementById("register-form");
const registerMessage = document.getElementById("register-message");
const registerButton = registerForm.querySelector("button");
const signInParams = new URLSearchParams();
const next = new URLSearchParams(window.location.search).get("next");

if (next) {
    signInParams.set("next", next);
    document.getElementById("register-sign-in").href = "./login.html?" + signInParams;
}

registerForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const fields = new FormData(registerForm);
    const password = fields.get("password");
    if (new TextEncoder().encode(password).length > 72) {
        registerMessage.textContent = "Use a password of at most 72 UTF-8 bytes.";
        return;
    }

    registerButton.disabled = true;
    registerMessage.textContent = "Creating your accountâ€¦";
    try {
        await BookingApi.request("/bms/customer", {
            name: fields.get("name").trim(),
            email: fields.get("email").trim(),
            password
        });
        signInParams.set("registered", "1");
        window.location.assign("./login.html?" + signInParams);
    } catch (error) {
        if (error.status === 409) {
            registerMessage.textContent = "An account with these details already exists. Try signing in.";
        } else if (error.status === 400) {
            registerMessage.textContent = "Check your name, email and password and try again.";
        } else {
            registerMessage.textContent = "Unable to create an account right now. Try again.";
        }
    } finally {
        registerButton.disabled = false;
    }
});
