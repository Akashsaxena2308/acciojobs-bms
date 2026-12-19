CREATE TABLE IF NOT EXISTS bms_movie
(
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    title            VARCHAR(120) NOT NULL,
    duration_minutes INT          NOT NULL
);

CREATE TABLE IF NOT EXISTS bms_customer
(
    id    BIGINT PRIMARY KEY AUTO_INCREMENT,
    name  VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL,
    CONSTRAINT uq_bms_customer_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS bms_theatre
(
    id   BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    UNIQUE (name, city)
);

CREATE TABLE IF NOT EXISTS bms_theatre_seat
(
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    theatre_id BIGINT      NOT NULL,
    label      VARCHAR(8)  NOT NULL,
    tier       VARCHAR(20) NOT NULL,
    UNIQUE (theatre_id, label),
    FOREIGN KEY (theatre_id) REFERENCES bms_theatre (id)
);


CREATE TABLE IF NOT EXISTS bms_show
(
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    movie_id   BIGINT   NOT NULL,
    theatre_id BIGINT   NOT NULL,
    starts_at  DATETIME NOT NULL,
    UNIQUE (theatre_id, starts_at),
    FOREIGN KEY (movie_id) REFERENCES bms_movie (id),
    FOREIGN KEY (theatre_id) REFERENCES bms_theatre (id)
);

CREATE TABLE IF NOT EXISTS bms_show_seat
(
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    show_id          BIGINT NOT NULL,
    physical_seat_id BIGINT NOT NULL,
    price_rupees     INT    NOT NULL,
    status           VARCHAR(12) NOT NULL DEFAULT 'AVAILABLE',
    UNIQUE (show_id, physical_seat_id),
    FOREIGN KEY (show_id) REFERENCES bms_show (id),
    FOREIGN KEY (physical_seat_id) REFERENCES bms_theatre_seat (id)
);

CREATE TABLE IF NOT EXISTS bms_account
(
    customer_id   BIGINT PRIMARY KEY,
    password_hash VARCHAR(100) NOT NULL,
    is_admin      BOOLEAN      NOT NULL DEFAULT FALSE,
    FOREIGN KEY (customer_id) REFERENCES bms_customer (id)
);

CREATE TABLE IF NOT EXISTS bms_booking
(
    ref         CHAR(36) PRIMARY KEY,
    customer_id BIGINT      NOT NULL,
    show_id     BIGINT      NOT NULL,
    state       VARCHAR(12) NOT NULL,
    expires_at  BIGINT      NOT NULL,
    created_at  BIGINT      NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES bms_customer (id),
    FOREIGN KEY (show_id) REFERENCES bms_show (id)
);

CREATE TABLE IF NOT EXISTS bms_booking_line (
                                                ref CHAR(36) NOT NULL,
                                                seat_id BIGINT NOT NULL,
                                                price INT NOT NULL,
                                                PRIMARY KEY (ref, seat_id),
                                                FOREIGN KEY (ref) REFERENCES bms_booking(ref),
                                                FOREIGN KEY (seat_id) REFERENCES bms_show_seat(id)
);

CREATE TABLE IF NOT EXISTS bms_claim (
                                         seat_id BIGINT PRIMARY KEY,
                                         ref CHAR(36) NOT NULL,
                                         deadline BIGINT NULL,
                                         FOREIGN KEY (seat_id) REFERENCES bms_show_seat(id),
                                         FOREIGN KEY (ref) REFERENCES bms_booking(ref)
);

