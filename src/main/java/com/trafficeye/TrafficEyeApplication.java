package com.trafficeye;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TrafficEyeApplication {

	public static void main(String[] args) {
		SpringApplication.run(TrafficEyeApplication.class, args);
	}

	@org.springframework.context.annotation.Bean
	org.springframework.boot.CommandLineRunner init(com.trafficeye.repository.VehicleRepository repository) {
		return args -> {
			if (repository.count() == 0) {
				com.trafficeye.model.Vehicle v = new com.trafficeye.model.Vehicle();
				v.setLicensePlate("UP32 AB 1234");
				v.setVehicleType("Car");
				v.setOwnerName("Vishal Verma");
				v.setOwnerContact("+91 9876543210");
				v.setAddress("Lucknow, UP");
				v.setManufacturer("Maruti Suzuki");
				v.setModel("Swift");
				v.setColor("Red");
				v.setRegistrationDate(java.time.LocalDate.parse("2023-01-15"));
				v.setStatus("Normal");
				repository.save(v);
				System.out.println("Seeded sample vehicle data");
			}
		};
	}
}
