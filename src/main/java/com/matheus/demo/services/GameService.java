package com.matheus.demo.services;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.matheus.demo.entities.Game;
import com.matheus.demo.repositories.GameRepository;

@Service
public class GameService {
	
	private final GameRepository gameRepository;
	
	@Autowired
	public GameService (GameRepository gameRepository) {
		this.gameRepository = gameRepository;
		
	}
	
	public Game getGameById(Long id) {
		return gameRepository.findById(id).orElse(null);
	}
	
	public List<Game> getAllGames(){
		return gameRepository.findAll();
	}
	
	public Game createGame(Game game) {
		return gameRepository.save(game);
	}
	
	// MultipartFile for the image property
	public Game updateGameById(Long id, Game newGame, MultipartFile thumbnail, double price, String category) {
		// Optional -> data type that may or not exist
		Optional<Game> optionalGame = gameRepository.findById(id);
		if(optionalGame.isPresent()) {
			Game existentGame = optionalGame.get();
			existentGame.setName(newGame.getName());
			existentGame.setPlatform(newGame.getPlatform());
			if(thumbnail != null && !thumbnail.isEmpty()) {
				try {
					byte[] imageBytes = thumbnail.getBytes();
					existentGame.setThumbnail(imageBytes);
				}catch(IOException e) {
					throw new RuntimeException("Error processing image ", e);
				}
			}
			existentGame.setPrice(newGame.getPrice());
			existentGame.setCategory(newGame.getCategory());
			return gameRepository.save(existentGame);			
		}else {
			return null;
		}	
	}
	
	public void deleteGameById(Long id) {
		gameRepository.deleteById(id);
	}
}
