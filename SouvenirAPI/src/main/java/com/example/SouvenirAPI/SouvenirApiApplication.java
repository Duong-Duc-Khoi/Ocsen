package com.example.SouvenirAPI;

import io.github.cdimascio.dotenv.Dotenv;
import javazoom.jl.player.Player;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.FileInputStream;

@SpringBootApplication
public class SouvenirApiApplication {

	public static void main(String[] args) {
//		new Thread(() -> {
//			while (true) {
//				try (FileInputStream fileInputStream = new FileInputStream("song.mp3")) {
//					Player player = new Player(fileInputStream);
//					player.play();
//				} catch (Exception e) {
//					e.printStackTrace();
//				}
//			}
//		}, "Music-Thread").start();

		Dotenv dotenv = Dotenv.configure().load();
		dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
		SpringApplication.run(SouvenirApiApplication.class, args);
	}

}
