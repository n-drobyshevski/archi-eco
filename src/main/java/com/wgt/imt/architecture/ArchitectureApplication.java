package com.wgt.imt.architecture;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Classe principale de l'application de location automobile.
 * Point d'entrée de l'application Spring Boot.
 * L'asynchrone sert aux écouteurs d'événements, la planification au traitement des contrats en retard.
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class ArchitectureApplication {
	
	/**
	 * Méthode principale qui lance l'application Spring Boot.
	 *
	 * @param args arguments de ligne de commande passés à l'application
	 */
	public static void main(String[] args) {
		SpringApplication.run(ArchitectureApplication.class, args);
	}

}
