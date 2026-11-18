package com.sendistudio.base;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.sendistudio.base.app.properties.AppProperties;
import com.sendistudio.base.app.properties.SecurityProperties;
import com.sendistudio.base.app.properties.ServerProperties;

@SpringBootApplication
@EnableConfigurationProperties({ AppProperties.class, ServerProperties.class, SecurityProperties.class })
public class MainApplication {

	// run with a profile: .\gradlew bootRun --args='--spring.profiles.active=local'
	public static void main(String[] args) {
		SpringApplication.run(MainApplication.class, args);
	}

}
