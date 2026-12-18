package com.revature.SpringGraphQLDemoScratch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EnableJpaRepositories("com.revature.SpringGraphQLDemoScratch.daos")
@ComponentScan("com.revature.SpringGraphQLDemoScratch")
@EntityScan("com.revature.SpringGraphQLDemoScratch.models")
@SpringBootApplication
public class SpringGraphQlDemoScratchApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringGraphQlDemoScratchApplication.class, args);
	}

}
