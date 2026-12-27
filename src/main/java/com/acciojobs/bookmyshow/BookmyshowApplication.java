package com.acciojobs.bookmyshow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookmyshowApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookmyshowApplication.class, args);
	}

//	{
//		HTML : {
//			HEAD : {
//				TITLE : "vlaue",
//				LINK : "CONNECT TO CSS",
//				SCRIPT : "LINKS JAVASCRIPT FILES"
//			},
//			BODY: {
//				DIV#id1 : {},
//				DIV#id2 : {},
//				SCRIPT : "LINKS JAVASCRIPT FILES"
//			},
//		}
//	}
	// HTML.HEAD.BODY.DIV[id1]
	// ID  --> Identify an element uniquely in DOM
	// CLASS --> Can identify an element --> But Not necessarily unique

	// Button1 -- Styling same
	// Button2 -- Styling same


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




//FIFO --> FIRST IN FIRST OUT


// KAFKA -->
// WHY KAFKA? ---> DATA COMMUNICATION --> PRODUCER DOES NOT NEED TO WAIT FOR CONSUMER
// DISTRIBUTED EVENT STORE AND STREAMING PLATFORM


// BMS --> USER --> BOOKING --> CONFIRM --> DATABASE UPDATED
// BMS --> KAFKA EVENT PRODUCE --> TOPIC1
// NOTIFICATION SERVICE --> CONSUMES EVENTS FROM TOPIC1
// MESSAGE --> EMAIL
// MAIL PIT --> TEMPORARY MAIL BOX [DEVELOPMENT]



//AI CHAT INTERFACE --> OLLAMA --> QWEN 3 MODEL

// AGENT  --> TOOLS --> MOVIES / SEARCH /  BOOKING / SHOWS DATA
