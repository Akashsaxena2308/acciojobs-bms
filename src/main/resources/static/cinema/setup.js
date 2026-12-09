"use strict";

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
            status.textContent = error.message;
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
    name: fields.get("name").trim(), email: fields.get("email").trim()
}), customer => {
    BookingApi.rememberCustomer(customer.id);
    return "Demo customer created · ID " + customer.id;
});
