package com.example.bookit;

import org.springframework.boot.SpringApplication;

public class TestBookItApplication {

	public static void main(String[] args) {
		SpringApplication.from(BookItApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
