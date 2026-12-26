package com.acciojobs.notifications.bookmyshow_notifications;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@SpringBootApplication
public class BookmyshowNotificationsApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookmyshowNotificationsApplication.class, args);
	}

	//RETRY POLICY
	// KAFKA BROKER --> MESSAGES READ --> ERROR
	// RETRY

	@Bean
	DefaultErrorHandler mailRetryHandler(){
		return new DefaultErrorHandler(new FixedBackOff(3000, FixedBackOff.UNLIMITED_ATTEMPTS));
	}

}
