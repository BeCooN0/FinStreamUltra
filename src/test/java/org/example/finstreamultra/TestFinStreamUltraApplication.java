package org.example.finstreamultra;

import org.springframework.boot.SpringApplication;

public class TestFinStreamUltraApplication {

	public static void main(String[] args) {
		SpringApplication.from(FinStreamUltraApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
