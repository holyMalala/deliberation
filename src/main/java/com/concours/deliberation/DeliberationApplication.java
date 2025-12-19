package com.concours.deliberation;

import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DeliberationApplication {

	public static void main(String[] args) {
		SpringApplication.run(DeliberationApplication.class, args);
	}

}

