"use strict";

const setupStatus = document.getElementById("setup-access");
const setupGrid = document.getElementById("setup-grid");

function showSetupAccess() {
    setupGrid.hidden = !BookingApi.isAdmin();
    setupStatus.textContent = "";
    if (!BookingApi.token()) {
        BookingApi.showSignIn(setupStatus, "Sign in with an admin account to open Setup.");
    } else if (setupGrid.hidden) {
        setupStatus.textContent = "Setup is available to administrators.";
    }
}

showSetupAccess();
window.addEventListener("pageshow", showSetupAccess);

function setupForm(id, endpoint, payload, afterSave) {
    const form = document.getElementById(id);
    const button = form.querySelector("button");
    const status = form.querySelector('[role="status"]');
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const fields = new FormData(form);
        button.disabled = true;
        status.textContent = "Saving…";
        try {
            const result = await BookingApi.request(endpoint(fields), payload(fields));
            status.textContent = afterSave(result);
        } catch (error) {
            if (error.status === 401) showSetupAccess();
            else if (error.status === 400 && id === "create-customer") {
                status.textContent = "Check the name, email and password. Passwords can use up to 72 UTF-8 bytes.";
            } else {
                status.textContent = error.message;
            }
        } finally {
            button.disabled = false;
        }
    });
}

function copyField(formId, name, value) {
    document.getElementById(formId).elements.namedItem(name).value = value;
}

setupForm("create-movie", () => "/bms/movies", fields => ({
    title: fields.get("title").trim(), durationMinutes: Number(fields.get("durationMinutes"))
}), movie => {
    copyField("create-screening", "movieId", movie.id);
    return "Movie created · ID " + movie.id;
});

setupForm("create-theatre", () => "/bms/theatre", fields => ({
    name: fields.get("name").trim(), city: fields.get("city").trim()
}), theatre => {
    copyField("create-layout", "theatreId", theatre.id);
    copyField("create-screening", "theatreId", theatre.id);
    return "Theatre created · ID " + theatre.id;
});

setupForm("create-layout", fields => "/bms/theatres/" + encodeURIComponent(fields.get("theatreId")) + "/layout",
    () => ({}), seats => "Layout ready · " + seats.length + " seats");

setupForm("create-screening", () => "/bms/schedule", fields => ({
    movieId: Number(fields.get("movieId")),
    theatreId: Number(fields.get("theatreId")),
    startsAt: fields.get("startsAt"),
    standardPrice: Number(fields.get("standardPrice")),
    premiumPrice: Number(fields.get("premiumPrice"))
}), show => "Screening created · ID " + show.id);

setupForm("create-customer", () => "/bms/customer", fields => ({
    name: fields.get("name").trim(),
    email: fields.get("email").trim(),
    password: fields.get("password")
}), customer => {
    document.getElementById("create-customer").reset();
    return "Customer created · ID " + customer.id;
});
