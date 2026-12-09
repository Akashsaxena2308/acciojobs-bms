"use strict";

const BookingApi = {
    async request(path, body) {
        const options = body === undefined ? undefined : {
            method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body)
        };
        const response = await fetch(path, options);
        const result = await response.json().catch(() => null);
        if (!response.ok) {
            const error = new Error(result?.message || result?.detail || "Request failed (" + response.status + ").");
            error.status = response.status;
            throw error;
        }
        return result;
    },
    validCustomerId(value) {
        return Number.isSafeInteger(Number(value)) && Number(value) > 0;
    },
    customerId() {
        return sessionStorage.getItem("bms-demo-customer") || "";
    },
    rememberCustomer(id) {
        sessionStorage.setItem("bms-demo-customer", String(id));
    },
    href(ref, customerId) {
        const params = new URLSearchParams({ ref, customerId });
        return "./booking.html?" + params.toString();
    }
};
