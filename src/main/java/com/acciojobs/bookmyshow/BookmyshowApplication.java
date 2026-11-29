package com.acciojobs.bookmyshow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookmyshowApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookmyshowApplication.class, args);
	}

}

// User movie book

// Movie Details

// Theatre Details --> Slots --> Seats layout --> Standard / Premium

// Theatre seats -- Status

// Locking

// Successfully seat booking


// Customer Endpoint
// Customer Entity --> connect to bms_customer
// Customer Types --> Input and View
// Repository --> Customer Repository -- Add one derived query --> To Check Unique Email
// Service --> Create / Get (id)
// Controller --> User request --> Service



// THEATRE SEATS Endpoint
// THEATRE SEAT ENTITY
// THEATRE SEAT REPOSITORY
// SERVICE --> LAYOUT --> 32 SEAT --> A,B,C,D --> 8 Seats --> A/B --> STANDARD, C/D --> PREMIUM
// CONTROLLER --> CREATES A THEATHRE WITH ABOVE LAYOUT


// MOVIE ID
// THEATRE ID
// START DATE
// TIME
// STANDARD SEAT PRICE
// PREMIUM SEAT PRICE