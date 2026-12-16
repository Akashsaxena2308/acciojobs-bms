"use strict";

const bookingMoney = new Intl.NumberFormat("en-IN", {
    style: "currency", currency: "INR", maximumFractionDigits: 0
});
const bookingDate = new Intl.DateTimeFormat("en-IN", {
    dateStyle: "medium", timeStyle: "short", timeZone: "Asia/Kolkata"
});
const bookingMessage = document.getElementById("booking-message");

function renderState(element, state) {
    const labels = { HELD: "Held", CONFIRMED: "Confirmed", CANCELLED: "Cancelled", EXPIRED: "Expired" };
    element.textContent = labels[state] ?? state;
    element.dataset.state = state;
}

function bookingCard(booking, customerId) {
    const link = document.createElement("a");
    link.className = "ticket ticket-row";
    link.href = BookingApi.href(booking.ref, customerId);

    const description = document.createElement("div");
    const title = document.createElement("strong");
    const date = document.createElement("p");
    const reference = document.createElement("p");
    title.textContent = "Screening #" + booking.showId;
    date.textContent = bookingDate.format(booking.createdAt) + " IST";
    reference.className = "ticket-ref";
    reference.textContent = booking.ref;
    description.append(title, date, reference);

    const state = document.createElement("span");
    state.className = "state-pill";
    renderState(state, booking.state);
    link.append(description, state);
    return link;
}

function initBookingList() {
    const form = document.getElementById("customer-picker");
    const input = document.getElementById("lookup-customer");
    const list = document.getElementById("booking-list");
    const params = new URLSearchParams(window.location.search);
    input.value = params.get("customerId") || BookingApi.customerId();
    let requestNumber = 0;

    async function loadList() {
        const customerId = input.value;
        if (!BookingApi.validCustomerId(customerId)) return;
        const request = ++requestNumber;
        BookingApi.rememberCustomer(customerId);
        list.replaceChildren();
        bookingMessage.textContent = "Loading bookings…";
        try {
            const bookings = await BookingApi.request("/bms/bookings?customerId=" + encodeURIComponent(customerId));
            if (request !== requestNumber) return;
            for (const booking of bookings) {
                list.append(bookingCard(booking, customerId));
            }
            bookingMessage.textContent = bookings.length ? "" : "This customer has no bookings.";
        } catch (error) {
            if (request === requestNumber) bookingMessage.textContent = error.message;
        }
    }

    form.addEventListener("submit", (event) => {
        event.preventDefault();
        if (!BookingApi.validCustomerId(input.value)) return;
        const url = new URL(window.location.href);
        url.searchParams.set("customerId", input.value);
        history.replaceState(null, "", url);
        void loadList();
    });
    void loadList();
}

function initBookingDetails() {
    const params = new URLSearchParams(window.location.search);
    const ref = params.get("ref");
    const customerId = params.get("customerId") || BookingApi.customerId();
    const path = "/bms/bookings/" + encodeURIComponent(ref);
    const receipt = document.getElementById("booking-details");
    const confirm = document.getElementById("confirm-ticket");
    const cancel = document.getElementById("cancel-ticket");
    const actions = document.getElementById("ticket-actions");
    let actionPending = false;
    if (!ref || !BookingApi.validCustomerId(customerId)) {
        bookingMessage.textContent = "Open a booking from My bookings.";
        return;
    }
    const ownerQuery = "?customerId=" + encodeURIComponent(customerId);
    document.getElementById("back-to-bookings").href = "./bookings.html" + ownerQuery;

    function render(booking) {
        document.getElementById("ticket-ref").textContent = booking.ref;
        renderState(document.getElementById("ticket-state"), booking.state);
        document.getElementById("ticket-show").textContent = "#" + booking.showId;
        const held = booking.state === "HELD";
        document.getElementById("ticket-expiry-row").hidden = !held;
        document.getElementById("ticket-expiry").textContent = held
            ? bookingDate.format(booking.expiresAt) + " IST" : "";

        const rows = document.getElementById("ticket-seats");
        rows.replaceChildren();
        for (const seat of booking.seats) {
            const row = document.createElement("tr");
            const label = document.createElement("td");
            const price = document.createElement("td");
            label.textContent = seat.label;
            price.textContent = bookingMoney.format(seat.priceRupees);
            row.append(label, price);
            rows.append(row);
        }
        document.getElementById("ticket-total").textContent = bookingMoney.format(booking.totalRupees);

        const confirmed = booking.state === "CONFIRMED";
        confirm.hidden = !held;
        cancel.hidden = !(held || confirmed);
        cancel.textContent = held ? "Cancel hold" : "Cancel booking";
        actions.hidden = confirm.hidden && cancel.hidden;
        receipt.hidden = false;
    }

    async function loadDetails() {
        bookingMessage.textContent = "Loading booking…";
        try {
            render(await BookingApi.request(path + ownerQuery));
            bookingMessage.textContent = "";
        } catch (error) {
            receipt.hidden = true;
            bookingMessage.textContent = error.status === 404 ? "Booking not found for this customer." : error.message;
        }
    }

    async function runBookingAction(action) {
        if (actionPending) return;
        actionPending = true;
        confirm.disabled = true;
        cancel.disabled = true;
        try {
            await BookingApi.request(path + "/" + action, {
                customerId: Number(customerId)
            });
            await loadDetails();
        } catch (error) {
            bookingMessage.textContent = error.message;
        } finally {
            actionPending = false;
            confirm.disabled = false;
            cancel.disabled = false;
        }
    }

    confirm.addEventListener("click", function () {
        void runBookingAction("confirm");
    });
    cancel.addEventListener("click", function () {
        if (window.confirm("Release all seats in this booking?")) {
            void runBookingAction("cancel");
        }
    });
    void loadDetails();
}

if (document.body.dataset.bookingPage === "list") initBookingList();
else initBookingDetails();
