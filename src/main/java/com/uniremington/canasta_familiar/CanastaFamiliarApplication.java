package com.uniremington.canasta_familiar;

import jakarta.servlet.Servlet;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;

/*
 * Clase principal que arranca la aplicación Spring Boot
 * Contiene el método main que inicia el contenedor de Spring
 */

@SpringBootApplication
public class CanastaFamiliarApplication {

	@Bean
	@ConditionalOnClass(name = "org.h2.server.web.JakartaWebServlet")
	ServletRegistrationBean<?> h2ConsoleServlet() throws ReflectiveOperationException {
		Class<?> servletClass = Class.forName("org.h2.server.web.JakartaWebServlet");
		Servlet servlet = (Servlet) servletClass.getDeclaredConstructor().newInstance();
		ServletRegistrationBean<Servlet> registrationBean =
				new ServletRegistrationBean<>(servlet, "/h2-console/*");
		registrationBean.addInitParameter("webAllowOthers", "true");
		registrationBean.addInitParameter("trace", "false");
		return registrationBean;
	}

	public static void main(String[] args) {
		SpringApplication.run(CanastaFamiliarApplication.class, args);
	}

}
