"use strict";

// Local poster/banner mapping; these image paths do not come from the movie API.
const movieArt = {
    "doomsday": { poster: "doomsday-poster.jpg", banner: "doomsday-banner.jpg" },
    "avengersdoomsday": { poster: "doomsday-poster.jpg", banner: "doomsday-banner.jpg" },
    "malnaddiaries": {
        poster: "pines.jpg",
        genre: "Kannada · Adventure",
        description: "A wildlife photographer and her grandfather follow an old trail through the Western Ghats."
    }
};

// Format an IST date as YYYY-MM-DD for comparisons and calendar inputs.
const indiaDate = new Intl.DateTimeFormat("en-CA", {
    year: "numeric", month: "2-digit", day: "2-digit", timeZone: "Asia/Kolkata"
});

// One day expressed in milliseconds.
const dayMs = 24 * 60 * 60 * 1000;
// Date chosen on the discovery page; empty means no preference.
let preferredDate = "";
// Theatre ID -> Promise, avoiding duplicate theatre requests.
const theatreRequests = new Map();
// Format prices as Indian rupees without decimal places.
const currency = new Intl.NumberFormat("en-IN", {
    style: "currency", currency: "INR", maximumFractionDigits: 0
});
// Sequence number used to ignore outdated movie/show-list responses.
let movieRequest = 0;
// Sequence number used to ignore outdated seat-map responses.
let seatRequest = 0;
// Show-seat ID -> selected seat data for the current screening.
let selectedSeats = new Map();
let activeShow = null;
let holdPending = false;

// Send a GET request to our backend, reject HTTP errors, and decode the JSON response.
async function getJson(path) {
    // HTTP response, including status and the body to decode.
    const response = await fetch(path);
    if (!response.ok) {
        throw new Error("Request failed (" + response.status + ")");
    }
    return response.json();
}

// Reuse a cached theatre request; remove failed requests so a later call can retry.
function getTheatre(theatreId) {
    if (!theatreRequests.has(theatreId)) {
        // Promise for the cached request.
        const request = getJson("/bms/theatre/" + encodeURIComponent(theatreId))
            .catch(function (error) {
                theatreRequests.delete(theatreId);
                throw error;
            });
        theatreRequests.set(theatreId, request);
    }
    return theatreRequests.get(theatreId);
}

// Mark only the chosen button as pressed within this container.
function markSelected(container, selected) {
    for (const button of container.querySelectorAll("button")) {
        button.setAttribute("aria-pressed", String(button === selected));
    }
}

// Create a styled button with its label and initial unselected state.
function createButton(label, className) {
    // Button element being created or wired to an action.
    const button = document.createElement("button");
    button.type = "button";
    button.className = className;
    button.textContent = label;
    button.setAttribute("aria-pressed", "false");
    return button;
}

// Turn a request error into a short message for the page.
function errorMessage(error) {
    return error.message === "Failed to fetch"
        ? "Could not connect to Spring Boot. Check that the server is running."
        : error.message + ". Try selecting again.";
}

// Build a date button showing Today, Tomorrow, or the weekday in IST.
function createDateButton(day) {
    // IST date used to build the button label.
    const date = new Date(day + "T12:00:00+05:30");
    // Text displayed on this button.
    const label = date.toLocaleDateString("en-IN", {
        day: "numeric", month: "short", timeZone: "Asia/Kolkata"
    });
    // Button element being created or wired to an action.
    const button = createButton("", "date");
    // Small label for Today, Tomorrow, or the weekday.
    const relative = document.createElement("small");
    // Current timestamp in milliseconds.
    const now = Date.now();
    if (day === indiaDate.format(now)) relative.textContent = "Today";
    else if (day === indiaDate.format(now + dayMs)) relative.textContent = "Tomorrow";
    else relative.textContent = date.toLocaleDateString("en-IN", { weekday: "short", timeZone: "Asia/Kolkata" });
    // Element displaying the formatted calendar date.
    const dateLabel = document.createElement("strong");
    dateLabel.textContent = label;
    button.dataset.day = day;
    button.append(relative, dateLabel);
    return button;
}

// Build the initial date choices and remember the date selected before choosing a movie.
function prepareDiscoveryDates() {
    // Container for the date buttons.
    const dates = document.getElementById("discovery-dates");
    // Date input used to choose a screening date.
    const calendar = document.getElementById("discovery-calendar");
    // Current timestamp in milliseconds.
    const now = Date.now();
    calendar.min = indiaDate.format(now);
    calendar.value = calendar.min;
    for (let offset = 0; offset < 3; offset++) {
        // Date string for this choice.
        const day = indiaDate.format(now + offset * dayMs);
        // Button element being created or wired to an action.
        const button = createDateButton(day);
        // Remember this date and highlight its button.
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
        // Existing date button matching the calendar value.
        const match = Array.from(dates.children).find(button => button.dataset.day === preferredDate);
        markSelected(dates, match);
    };
}

// Update the banner, title and description; link its action to the matching movie card.
function showFeaturedMovie(movie, artwork, movieButton, featureTab) {
    // Featured movie banner element.
    const hero = document.getElementById("hero");
    // Banner action that opens the featured movie’s showtimes.
    const featureButton = document.getElementById("featured-showtimes");
    // Element displaying movie duration and optional genre.
    const duration = document.getElementById("featured-duration");
    // Element displaying the optional local movie description.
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

// PAGE ---> Movies list --> Backend --> API Call
// fetch --> GET API call --> "/bms/movies" --> Movies list
// Button Card --> Movie image | Movie Title | Movie Duration

// Fetch movies and build their cards and featured tabs using local artwork.
async function loadMovies() {
    // DOM container receiving the generated buttons or venue groups.
    const list = document.getElementById("movie-list");
    // DOM message element for loading, empty, or error feedback.
    const status = document.getElementById("movie-status");
    // Container for featured movie tabs.
    const features = document.getElementById("featured-movies");
    status.textContent = "Loading movies…";
    try {
        // Movie objects returned by the backend.
        const movies = await getJson("/bms/movies");
        status.textContent = movies.length ? "" : "There are no movies in the catalogue yet.";
        movies.forEach(function (movie, index) {
            // Button element being created or wired to an action.
            const button = createButton("", "movie");
            // Poster image element for this movie.
            const image = document.createElement("img");
            // Movie title normalised to match a local artwork key.
            const key = movie.title.toLowerCase().replace(/[^a-z0-9]/g, "");
            // Matching local artwork, or the default poster.
            const artwork = movieArt[key] || { poster: "pune.jpg" };
            image.src = "./art/" + artwork.poster;
            image.alt = "";
            // Container grouping the card’s duration, title, and action text.
            const copy = document.createElement("span");
            copy.className = "movie-copy";
            // Element displaying the backend movie title.
            const title = document.createElement("strong");
            title.textContent = movie.title;
            // Element displaying movie duration and optional genre.
            const duration = document.createElement("small");
            duration.textContent = (artwork.genre ? artwork.genre + " / " : "") + movie.durationMinutes + " min";
            // Card text inviting the user to view showtimes.
            const action = document.createElement("span");
            action.className = "movie-action";
            action.textContent = "View showtimes →";
            copy.append(duration, title, action);
            button.append(image, copy);
            // Select this movie and request its screenings.
            button.onclick = function () {
                markSelected(list, button);
                loadShows(movie);
            };
            list.append(button);
            // Button that switches the featured banner to this movie.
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

// Convert the backend showtime into a JavaScript Date using the IST offset.
function screeningDate(show) {
    // startAt is a local showtime supplied by the backend. Interpret it as IST.
    return new Date(show.startAt + "+05:30");
}

// Invalidate earlier seat requests, clear the selection, and hide the old seat map.
function clearSeatMap() {
    seatRequest++;
    activeShow = null;
    document.getElementById("hold-form").hidden = true;
    document.getElementById("hold-message").textContent = "";
    selectedSeats = new Map();
    renderSelection();
    document.getElementById("seat-section").hidden = true;
}

// Fetch this movie’s shows, keep future Pune screenings, and build date choices.
async function loadShows(movie) {
    // This lookup’s sequence number; only the latest lookup may update the page.
    const request = ++movieRequest;
    // Container for the date buttons.
    const dates = document.getElementById("show-dates");
    // DOM container receiving the generated buttons or venue groups.
    const list = document.getElementById("show-list");
    // DOM message element for loading, empty, or error feedback.
    const status = document.getElementById("show-status");
    // Date input used to choose a screening date.
    const calendar = document.getElementById("show-calendar");
    // Wrapper shown when screening dates are available.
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
        // All screenings returned for the selected movie.
        const allShows = await getJson("/bms/shows?movieId=" + encodeURIComponent(movie.id));
        if (request !== movieRequest) return;
        // Screenings whose start time is still in the future.
        const upcoming = allShows.filter(function (show) {
            return screeningDate(show).getTime() > Date.now();
        });
        // Unique theatre IDs belonging to the upcoming screenings.
        const theatreIds = [...new Set(upcoming.map(show => show.theatreId))];
        // Theatre details fetched together for the city check.
        const theatres = await Promise.all(theatreIds.map(getTheatre));
        if (request !== movieRequest) return;
        // IDs of theatres whose city is Pune.
        const puneTheatres = new Set(theatres
            .filter(theatre => theatre.city.trim().toLowerCase() === "pune")
            .map(theatre => theatre.id));
        // Upcoming screenings belonging to Pune theatres.
        const puneShows = upcoming.filter(show => puneTheatres.has(show.theatreId));
        if (!puneShows.length) {
            status.textContent = "No upcoming Pune screenings for this movie.";
            return;
        }
        status.textContent = "";
        // Date string -> screenings on that date.
        const byDate = new Map();
        for (const show of puneShows) {
            // YYYY-MM-DD portion of a showtime.
            const dateKey = show.startAt.slice(0, 10);
            if (!byDate.has(dateKey)) byDate.set(dateKey, []);
            byDate.get(dateKey).push(show);
        }
        // Available screening dates sorted chronologically.
        const days = Array.from(byDate.keys()).sort();
        calendar.min = indiaDate.format(Date.now());
        calendarLabel.hidden = false;
        for (const dateKey of days) {
            // Screenings for the date represented by this button.
            const shows = byDate.get(dateKey);
            // Button element being created or wired to an action.
            const button = createDateButton(dateKey);
            // Render this date’s cached screenings without another API request.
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

// Group the selected date’s shows by theatre and create clickable showtime buttons.
function renderShowtimes(shows) {
    clearSeatMap();
    // Container for the theatre groups and showtime buttons.
    const list = document.getElementById("show-list");
    list.replaceChildren();
    // Theatre ID -> screenings at that venue.
    const byTheatre = new Map();
    for (const show of shows) {
        if (!byTheatre.has(show.theatreId)) byTheatre.set(show.theatreId, []);
        byTheatre.get(show.theatreId).push(show);
    }
    for (const group of byTheatre.values()) {
        // DOM container grouping a theatre name and its showtimes.
        const venue = document.createElement("div");
        venue.className = "venue";
        // Element displaying the theatre name.
        const name = document.createElement("strong");
        name.textContent = group[0].theatre;
        // Container for this theatre’s time buttons.
        const times = document.createElement("div");
        times.className = "show-times";
        for (const show of group) {
            // Text displayed on this button.
            const label = screeningDate(show).toLocaleTimeString("en-IN", {
                hour: "numeric", minute: "2-digit", timeZone: "Asia/Kolkata"
            });
            // Button element being created or wired to an action.
            const button = createButton(label, "time");
            // Select this showtime and load its seat map.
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

async function loadSeatMap(show, preserveHoldMessage = false) {
    const request = ++seatRequest;
    const status = document.getElementById("seat-status");
    const content = document.getElementById("seat-content");
    const detail = document.getElementById("screening-detail");

    //DOCUMENT -- DOM --> Object --> Getters
    // document.getElementId --> ID --> propertry

    // status --> Object --> textContent --> "Loading seat"

    activeShow = null;
    selectedSeats = new Map();
    document.getElementById("hold-form").hidden = true;
    if (!preserveHoldMessage) document.getElementById("hold-message").textContent = "";
    renderSelection();
    document.getElementById("seat-section").hidden = false;
    content.hidden = true;
    status.textContent = "Loading seat";
    detail.textContent = show.theatre + " . " + show.startAt.replace("T", " ") + " IST";

    try {
        const map = await getJson("/bms/shows/" + show.id + "/seat");
        if(request!= seatRequest) return;
        status.textContent = map.availableCount + " of " + map.seats.length + " seats available";
        activeShow = show;
        renderSeats(map.seats);
        content.hidden = false;
        document.getElementById("hold-form").hidden = false;
    }
    catch (error) {
        if(request === seatRequest) status.textContent = errorMessage(error);
    }
}

// Replace the seat grid with row buttons and wire local selection toggles.
function renderSeats(seats) {
    // Existing DOM container for the seat rows.
    const grid = document.getElementById("seat-grid");
    grid.replaceChildren();
    // Row label -> DOM row element, such as A or B.
    const rows = new Map();
    for (const seat of seats) {
        // Seat label with trailing digits removed, such as A1 -> A.
        const rowName = seat.label.replace(/[0-9]+$/, "");
        if (!rows.has(rowName)) {
            // New DOM row that will hold seat buttons.
            const row = document.createElement("div");
            row.className = "seat-row";
            rows.set(rowName, row);
            grid.append(row);
        }
        // Button element being created or wired to an action.
        const button = createButton(seat.label, seat.tier === "PREMIUM" ? "seat premium" : "seat");
        button.disabled = seat.status !== "AVAILABLE";
        button.title = seat.label + " · " + currency.format(seat.priceRupees) + " · " + seat.status;
        button.setAttribute("aria-label", button.title);
        // Toggle this seat locally, then refresh the price summary.
        button.onclick = function () {
            if (holdPending) return;
            const message = document.getElementById("hold-message");
            message.textContent = "";
            if (!selectedSeats.has(seat.showSeatId) && selectedSeats.size >= 8) {
                message.textContent = "Choose at most eight seats.";
                return;
            }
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

// Recalculate selected labels, tier subtotals, total price, and Clear button state.
function renderSelection() {
    // Display labels of the currently selected seats.
    const labels = [];
    // Combined price of selected Standard seats.
    let standard = 0;
    // Combined price of selected Premium seats.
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
    // Whether at least one seat is selected.
    const hasSelection = labels.length > 0;
    document.getElementById("total").textContent = hasSelection
        ? currency.format(standard + premium) : "";
    // DOM element displaying the two tier subtotals.
    const breakdown = document.getElementById("tier-summary");
    breakdown.hidden = !hasSelection;
    breakdown.textContent = hasSelection
        ? "Standard: " + currency.format(standard) + " · Premium: " + currency.format(premium)
        : "";
    document.getElementById("clear-selection").disabled = !hasSelection || holdPending;
    document.getElementById("hold-submit").disabled = !activeShow || !hasSelection || holdPending;
}

// Return to movie discovery and prevent pending responses from restoring old content.
document.getElementById("back-to-movies").onclick = function () {
    movieRequest++;
    clearSeatMap();
    document.getElementById("booking").hidden = true;
    document.getElementById("discovery").hidden = false;
    // Previously selected movie card, used to restore keyboard focus.
    const selectedMovie = document.querySelector('.movie[aria-pressed="true"]');
    if (selectedMovie) selectedMovie.focus();
};

document.getElementById("clear-selection").onclick = function () {
    if (holdPending) return;
    selectedSeats.clear();
    for (const button of document.querySelectorAll("#seat-grid button[aria-pressed='true']")) {
        button.setAttribute("aria-pressed", "false");
    }
    document.getElementById("hold-message").textContent = "";
    renderSelection();
};

const holdForm = document.getElementById("hold-form");
document.getElementById("hold-customer").value = BookingApi.customerId();

holdForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const customerId = document.getElementById("hold-customer").value;
    const show = activeShow;
    if (holdPending || !show || !selectedSeats.size || !BookingApi.validCustomerId(customerId)) return;

    const message = document.getElementById("hold-message");
    holdPending = true;
    BookingApi.rememberCustomer(customerId);
    renderSelection();
    message.textContent = "Placing the hold…";
    try {
        const hold = await BookingApi.request("/bms/shows/" + show.id + "/holds", {
            customerId: Number(customerId),
            showSeatIds: Array.from(selectedSeats.keys())
        });
        window.location.assign(BookingApi.href(hold.ref, customerId));
    } catch (error) {
        if (activeShow === show) {
            message.textContent = error.message;
            if (error.status === 409) await loadSeatMap(show, true);
        }
    } finally {
        holdPending = false;
        renderSelection();
    }
});

// Initialise the date controls, then request the movie catalogue on page load.
prepareDiscoveryDates();
loadMovies();
