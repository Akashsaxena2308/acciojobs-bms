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

function bookingCard(booking) {
    const link = document.createElement("a");
    link.className = "ticket ticket-row";
    link.href = BookingApi.href(booking.ref);

    const description = document.createElement("div");
    const title = document.createElement("strong");
    const venue = document.createElement("p");
    const date = document.createElement("p");
    const reference = document.createElement("p");
    title.textContent = "Screening #" + booking.showId;
    venue.hidden = true;
    date.textContent = "Booked " + bookingDate.format(booking.createdAt) + " IST";
    reference.className = "ticket-ref";
    reference.textContent = booking.ref;
    description.append(title, venue, date, reference);

    const state = document.createElement("span");
    state.className = "state-pill";
    renderState(state, booking.state);
    link.append(description, state);
    return { link, title, venue, date };
}

async function fetchCatalogue(path) {
    const response = await fetch(path);
    if (!response.ok) throw new Error("Catalogue request failed");
    return response.json();
}

function formatShowtime(startAt) {
    const date = new Date(startAt + "+05:30");
    return Number.isNaN(date.getTime()) ? "" : bookingDate.format(date) + " IST";
}

async function findCatalogueShows(showIds, onShow) {
    // Booking history contains show IDs. The public catalogue lists shows by movie.
    const pending = new Set(showIds);
    const movies = await fetchCatalogue("/bms/movies");
    const batchSize = 4;
    for (let first = 0; first < movies.length && pending.size; first += batchSize) {
        const batch = movies.slice(first, first + batchSize);
        const results = await Promise.allSettled(batch.map(movie =>
            fetchCatalogue("/bms/shows?movieId=" + encodeURIComponent(movie.id))
        ));
        for (const result of results) {
            if (result.status !== "fulfilled") continue;
            for (const show of result.value) {
                if (pending.delete(show.id)) onShow(show);
            }
        }
    }
}

async function initBookingList() {
    if (!BookingApi.token()) {
        BookingApi.showSignIn(bookingMessage, "Sign in to see your bookings.");
        return;
    }

    const list = document.getElementById("booking-list");
    bookingMessage.textContent = "Loading bookings…";
    try {
        const bookings = await BookingApi.request("/bms/bookings");
        const cardsByShow = new Map();
        for (const booking of bookings) {
            const card = bookingCard(booking);
            list.append(card.link);
            if (!cardsByShow.has(booking.showId)) cardsByShow.set(booking.showId, []);
            cardsByShow.get(booking.showId).push(card);
        }
        bookingMessage.textContent = bookings.length ? "" : "You have no bookings yet.";
        if (cardsByShow.size) {
            // Keep the original cards useful if catalogue details are unavailable.
            void findCatalogueShows(cardsByShow.keys(), show => {
                const showtime = formatShowtime(show.startAt);
                for (const card of cardsByShow.get(show.id)) {
                    if (show.movie) card.title.textContent = show.movie;
                    if (show.theatre) {
                        card.venue.textContent = show.theatre;
                        card.venue.hidden = false;
                    }
                    if (showtime) card.date.textContent = showtime;
                }
            }).catch(() => {});
        }
    } catch (error) {
        if (error.status === 401) BookingApi.showSignIn(bookingMessage);
        else bookingMessage.textContent = error.message;
    }
}

function initBookingDetails() {
    const params = new URLSearchParams(window.location.search);
    const ref = params.get("ref");
    const path = "/bms/bookings/" + encodeURIComponent(ref);
    const receipt = document.getElementById("booking-details");
    const confirm = document.getElementById("confirm-ticket");
    const cancel = document.getElementById("cancel-ticket");
    const actions = document.getElementById("ticket-actions");
    let actionPending = false;
    let screeningLookupStarted = false;
    if (!ref) {
        bookingMessage.textContent = "Open a booking from My bookings.";
        return;
    }
    if (!BookingApi.token()) {
        BookingApi.showSignIn(bookingMessage, "Sign in to see this booking.");
        return;
    }

    function renderScreening(showId) {
        document.getElementById("ticket-show").textContent = "#" + showId;
        if (screeningLookupStarted) return;
        screeningLookupStarted = true;

        void findCatalogueShows([showId], show => {
            if (show.movie) document.getElementById("ticket-heading").textContent = show.movie;
            if (show.theatre) {
                document.getElementById("ticket-venue").textContent = show.theatre;
                document.getElementById("ticket-venue-row").hidden = false;
            }
            const showtime = formatShowtime(show.startAt);
            if (showtime) {
                document.getElementById("ticket-showtime").textContent = showtime;
                document.getElementById("ticket-showtime-row").hidden = false;
            }
            if (show.movie && show.theatre) {
                document.getElementById("ticket-show-row").hidden = true;
            }
        }).catch(() => {
            screeningLookupStarted = false;
        });
    }

    function render(booking) {
        document.getElementById("ticket-ref").textContent = booking.ref;
        renderState(document.getElementById("ticket-state"), booking.state);
        renderScreening(booking.showId);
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
            render(await BookingApi.request(path));
            bookingMessage.textContent = "";
        } catch (error) {
            receipt.hidden = true;
            if (error.status === 401) BookingApi.showSignIn(bookingMessage);
            else bookingMessage.textContent = error.status === 404 ? "Booking not found for this account." : error.message;
        }
    }

    async function runBookingAction(action) {
        if (actionPending) return;
        actionPending = true;
        confirm.disabled = true;
        cancel.disabled = true;
        try {
            await BookingApi.request(path + "/" + action, undefined, "POST");
            await loadDetails();
        } catch (error) {
            if (error.status === 401) {
                receipt.hidden = true;
                BookingApi.showSignIn(bookingMessage);
            } else {
                bookingMessage.textContent = error.message;
            }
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

window.addEventListener("pageshow", (event) => {
    if (event.persisted) window.location.reload();
});

if (document.body.dataset.bookingPage === "list") initBookingList();
else initBookingDetails();
