package com.acciojobs.notifications.bookmyshow_notifications;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Component
public class BookingEmails {

    private static final Logger log = LoggerFactory.getLogger(BookingEmails.class);

    private final JavaMailSender mail;

    private final JsonMapper json;

    private final String sender;

    BookingEmails(JavaMailSender mail, JsonMapper json,@Value("${bms.mail.from}") String sender){
        this.mail = mail;
        this.json = json;
        this.sender = sender;
    }

    public record BookingConfirmed(String ref,
                                   String email,
                                   String movie,
                                   String theatre,
                                   String startsAt,
                                   List<String> seats,
                                   int totalRupees) {
    }

    @KafkaListener(topics = "bookmyshow-booking-confirmed-v1")
    void send(String payload){
        BookingConfirmed booking = json.readValue(payload, BookingConfirmed.class);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(booking.email());
        message.setSubject("BookingMySHow booking confirmed");
        message.setText("""
                Your BookMyShow booking is confirmed.
                
                Booking Reference : %s
                Movie : %s
                Theatre : %s
                Showtime : %s
                Seats : %s
                Total : INR %d
                
                You can view this booking under My bookings.
                """.formatted(booking.ref(), booking.movie(), booking.theatre(),
                booking.startsAt().replace('T', ' '),
                String.join(", ", booking.seats()),
                booking.totalRupees()));
        mail.send(message);
        log.info("Delivered confirmation email for booking {}", booking.ref());
    }



}
