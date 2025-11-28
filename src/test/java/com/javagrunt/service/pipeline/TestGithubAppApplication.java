package com.javagrunt.service.pipeline;

import org.springframework.boot.SpringApplication;

public class TestGithubAppApplication {

	public static void main(String[] args) {
		SpringApplication.from(Application::main).with(TestcontainersConfiguration.class).run(args);
	}

}
