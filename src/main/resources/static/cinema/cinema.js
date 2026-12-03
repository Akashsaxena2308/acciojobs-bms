"use strict";

const movieArt = {
    "doomsday": { poster: "doomsday-poster.jpg", banner: "doomsday-banner.jpg" },
    "avengersdoomsday": { poster: "doomsday-poster.jpg", banner: "doomsday-banner.jpg" },
    "malnaddiaries": {
        poster: "pines.jpg",
        genre: "Kannada · Adventure",
        description: "A wildlife photographer and her grandfather follow an old trail through the Western Ghats."
    }
};
const indiaDate = new Intl.DateTimeFormat("en-CA", {
    year: "numeric", month: "2-digit", day: "2-digit", timeZone: "Asia/Kolkata"
});
const dayMs = 24 * 60 * 60 * 1000;
let preferredDate = "";
const theatreRequests = new Map();
const currency = new Intl.NumberFormat("en-IN", {
    style: "currency", currency: "INR", maximumFractionDigits: 0
});
let movieRequest = 0;
let seatRequest = 0;
let selectedSeats = new Map();

async function getJson(path) {
    const response = await fetch(path);
    if (!response.ok) {
        throw new Error("Request failed (" + response.status + ")");
    }
    return response.json();
}

function getTheatre(theatreId) {
    if (!theatreRequests.has(theatreId)) {
        const request = getJson("/bms/theatre/" + encodeURIComponent(theatreId))
            .catch(function (error) {
                theatreRequests.delete(theatreId);
                throw error;
            });
        theatreRequests.set(theatreId, request);
    }
    return theatreRequests.get(theatreId);
}

function markSelected(container, selected) {
    for (const button of container.querySelectorAll("button")) {
        button.setAttribute("aria-pressed", String(button === selected));
    }
}

function createButton(label, className) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = className;
    button.textContent = label;
    button.setAttribute("aria-pressed", "false");
    return button;
}

function errorMessage(error) {
    return error.message === "Failed to fetch"
        ? "Could not connect to Spring Boot. Check that the server is running."
        : error.message + ". Try selecting again.";
}

function createDateButton(day) {
    const date = new Date(day + "T12:00:00+05:30");
    const label = date.toLocaleDateString("en-IN", {
        day: "numeric", month: "short", timeZone: "Asia/Kolkata"
    });
    const button = createButton("", "date");
    const relative = document.createElement("small");
    const now = Date.now();
    if (day === indiaDate.format(now)) relative.textContent = "Today";
    else if (day === indiaDate.format(now + dayMs)) relative.textContent = "Tomorrow";
    else relative.textContent = date.toLocaleDateString("en-IN", { weekday: "short", timeZone: "Asia/Kolkata" });
    const dateLabel = document.createElement("strong");
    dateLabel.textContent = label;
    button.dataset.day = day;
    button.append(relative, dateLabel);
    return button;
}

function prepareDiscoveryDates() {
    const dates = document.getElementById("discovery-dates");
    const calendar = document.getElementById("discovery-calendar");
    const now = Date.now();
    calendar.min = indiaDate.format(now);
    calendar.value = calendar.min;
    for (let offset = 0; offset < 3; offset++) {
        const day = indiaDate.format(now + offset * dayMs);
        const button = createDateButton(day);
        button.onclick = function () {
            preferredDate = day;
            calendar.value = day;
            markSelected(dates, button);
        };
        dates.append(button);
    }
    markSelected(dates, dates.firstElementChild);
    calendar.onchange = function () {
        preferredDate = calendar.value;
        const match = Array.from(dates.children).find(button => button.dataset.day === preferredDate);
        markSelected(dates, match);
    };
}

function showFeaturedMovie(movie, artwork, movieButton, featureTab) {
    const hero = document.getElementById("hero");
    const featureButton = document.getElementById("featured-showtimes");
    const duration = document.getElementById("featured-duration");
    const description = document.getElementById("featured-description");
    document.getElementById("page-title").textContent = movie.title;
    hero.style.setProperty("--hero-art", 'url("./art/' + (artwork.banner || artwork.poster) + '")');
    duration.textContent = (artwork.genre ? artwork.genre + " · " : "") + movie.durationMinutes + " min";
    duration.hidden = false;
    description.textContent = artwork.description || "";
    description.hidden = !artwork.description;
    featureButton.hidden = false;
    featureButton.onclick = function () {
        movieButton.click();
    };
    markSelected(document.getElementById("featured-movies"), featureTab);
}

async function loadMovies() {
    const list = document.getElementById("movie-list");
    const status = document.getElementById("movie-status");
    const features = document.getElementById("featured-movies");
    status.textContent = "Loading movies…";
    try {
        const movies = await getJson("/bms/movies");
        status.textContent = movies.length ? "" : "There are no movies in the catalogue yet.";
        movies.forEach(function (movie, index) {
            const button = createButton("", "movie");
            const image = document.createElement("img");
            const key = movie.title.toLowerCase().replace(/[^a-z0-9]/g, "");
            const artwork = movieArt[key] || { poster: "pune.jpg" };
            image.src = "./art/" + artwork.poster;
            image.alt = "";
            const copy = document.createElement("span");
            copy.className = "movie-copy";
            const title = document.createElement("strong");
            title.textContent = movie.title;
            const duration = document.createElement("small");
            duration.textContent = (artwork.genre ? artwork.genre + " / " : "") + movie.durationMinutes + " min";
            const action = document.createElement("span");
            action.className = "movie-action";
            action.textContent = "View showtimes →";
            copy.append(duration, title, action);
            button.append(image, copy);
            button.onclick = function () {
                markSelected(list, button);
                loadShows(movie);
            };
            list.append(button);
            const featureTab = createButton("", "feature-tab");
            featureTab.setAttribute("aria-label", "Feature " + movie.title);
            featureTab.onclick = function () {
                showFeaturedMovie(movie, artwork, button, featureTab);
            };
            features.append(featureTab);
            if (index === 0) featureTab.click();
        });
    } catch (error) {
        status.textContent = errorMessage(error);
    }
}

function screeningDate(show) {
    // startAt is a local showtime supplied by the backend. Interpret it as IST.
    return new Date(show.startAt + "+05:30");
}

function clearSeatMap() {
    seatRequest++;
    selectedSeats = new Map();
    renderSelection();
    document.getElementById("seat-section").hidden = true;
}

async function loadShows(movie) {
    const request = ++movieRequest;
    const dates = document.getElementById("show-dates");
    const list = document.getElementById("show-list");
    const status = document.getElementById("show-status");
    const calendar = document.getElementById("show-calendar");
    const calendarLabel = document.getElementById("calendar-label");
    calendarLabel.hidden = true;
    clearSeatMap();
    document.getElementById("discovery").hidden = true;
    document.getElementById("booking").hidden = false;
    document.getElementById("back-to-movies").focus();
    document.getElementById("selected-title").textContent = movie.title;
    dates.replaceChildren();
    list.replaceChildren();
    status.textContent = "Loading screenings…";
    try {
        const allShows = await getJson("/bms/shows?movieId=" + encodeURIComponent(movie.id));
        if (request !== movieRequest) return;
        const upcoming = allShows.filter(function (show) {
            return screeningDate(show).getTime() > Date.now();
        });
        const theatreIds = [...new Set(upcoming.map(show => show.theatreId))];
        const theatres = await Promise.all(theatreIds.map(getTheatre));
        if (request !== movieRequest) return;
        const puneTheatres = new Set(theatres
            .filter(theatre => theatre.city.trim().toLowerCase() === "pune")
            .map(theatre => theatre.id));
        const puneShows = upcoming.filter(show => puneTheatres.has(show.theatreId));
        if (!puneShows.length) {
            status.textContent = "No upcoming Pune screenings for this movie.";
            return;
        }
        status.textContent = "";
        const byDate = new Map();
        for (const show of puneShows) {
            const dateKey = show.startAt.slice(0, 10);
            if (!byDate.has(dateKey)) byDate.set(dateKey, []);
            byDate.get(dateKey).push(show);
        }
        const days = Array.from(byDate.keys()).sort();
        calendar.min = indiaDate.format(Date.now());
        calendarLabel.hidden = false;
        for (const dateKey of days) {
            const shows = byDate.get(dateKey);
            const button = createDateButton(dateKey);
            button.onclick = function () {
                calendar.value = dateKey;
                status.textContent = "";
                markSelected(dates, button);
                renderShowtimes(shows);
            };
            dates.append(button);
        }
        calendar.onchange = function () {
            for (const button of dates.children) {
                if (button.dataset.day === calendar.value) {
                    button.click();
                    return;
                }
            }
            markSelected(dates);
            renderShowtimes([]);
            status.textContent = "No screenings on this date.";
        };
        if (preferredDate) {
            calendar.value = preferredDate;
            calendar.onchange();
        } else {
            dates.firstElementChild.click();
        }
    } catch (error) {
        if (request === movieRequest) status.textContent = errorMessage(error);
    }
}

function renderShowtimes(shows) {
    clearSeatMap();
    const list = document.getElementById("show-list");
    list.replaceChildren();
    const byTheatre = new Map();
    for (const show of shows) {
        if (!byTheatre.has(show.theatreId)) byTheatre.set(show.theatreId, []);
        byTheatre.get(show.theatreId).push(show);
    }
    for (const group of byTheatre.values()) {
        const venue = document.createElement("div");
        venue.className = "venue";
        const name = document.createElement("strong");
        name.textContent = group[0].theatre;
        const times = document.createElement("div");
        times.className = "show-times";
        for (const show of group) {
            const label = screeningDate(show).toLocaleTimeString("en-IN", {
                hour: "numeric", minute: "2-digit", timeZone: "Asia/Kolkata"
            });
            const button = createButton(label, "time");
            button.onclick = function () {
                markSelected(list, button);
                loadSeatMap(show);
            };
            times.append(button);
        }
        venue.append(name, times);
        list.append(venue);
    }
}

// Live-code this function with the class. The rest of the page is prepared.
async function loadSeatMap(show) {
    const request = ++seatRequest;
    const status = document.getElementById("seat-status");
    const content = document.getElementById("seat-content");
    const detail = document.getElementById("screening-detail");
    selectedSeats = new Map();
    renderSelection();
    document.getElementById("seat-section").hidden = false;
    content.hidden = true;
    status.textContent = "Loading seats…";
    detail.textContent = show.theatre + " · " + show.startAt.replace("T", " ") + " IST";
    try {
        const map = await getJson("/bms/shows/" + show.id + "/seat");
        if (request !== seatRequest) return;
        status.textContent = map.availableCount + " of " + map.seats.length + " seats available";
        renderSeats(map.seats);
        document.getElementById("clear-selection").onclick = function () {
            selectedSeats.clear();
            renderSeats(map.seats);
        };
        content.hidden = false;
    } catch (error) {
        if (request === seatRequest) status.textContent = errorMessage(error);
    }
}

function renderSeats(seats) {
    const grid = document.getElementById("seat-grid");
    grid.replaceChildren();
    const rows = new Map();
    for (const seat of seats) {
        const rowName = seat.label.replace(/[0-9]+$/, "");
        if (!rows.has(rowName)) {
            const row = document.createElement("div");
            row.className = "seat-row";
            rows.set(rowName, row);
            grid.append(row);
        }
        const button = createButton(seat.label, seat.tier === "PREMIUM" ? "seat premium" : "seat");
        button.disabled = seat.status !== "AVAILABLE";
        button.title = seat.label + " · " + currency.format(seat.priceRupees) + " · " + seat.status;
        button.setAttribute("aria-label", button.title);
        button.onclick = function () {
            if (selectedSeats.has(seat.showSeatId)) {
                selectedSeats.delete(seat.showSeatId);
            } else {
                selectedSeats.set(seat.showSeatId, seat);
            }
            button.setAttribute("aria-pressed", String(selectedSeats.has(seat.showSeatId)));
            renderSelection();
        };
        rows.get(rowName).append(button);
    }
    renderSelection();
}

function renderSelection() {
    const labels = [];
    let standard = 0;
    let premium = 0;
    for (const seat of selectedSeats.values()) {
        labels.push(seat.label);
        if (seat.tier === "PREMIUM") {
            premium += seat.priceRupees;
        } else {
            standard += seat.priceRupees;
        }
    }
    document.getElementById("selection").textContent = labels.length
        ? "Selected " + labels.join(", ") : "Choose seats to preview the price";
    const hasSelection = labels.length > 0;
    document.getElementById("total").textContent = hasSelection
        ? currency.format(standard + premium) : "";
    const breakdown = document.getElementById("tier-summary");
    breakdown.hidden = !hasSelection;
    breakdown.textContent = hasSelection
        ? "Standard: " + currency.format(standard) + " · Premium: " + currency.format(premium)
        : "";
    document.getElementById("clear-selection").disabled = !hasSelection;
}

document.getElementById("back-to-movies").onclick = function () {
    movieRequest++;
    clearSeatMap();
    document.getElementById("booking").hidden = true;
    document.getElementById("discovery").hidden = false;
    const selectedMovie = document.querySelector('.movie[aria-pressed="true"]');
    if (selectedMovie) selectedMovie.focus();
};

prepareDiscoveryDates();
loadMovies();
