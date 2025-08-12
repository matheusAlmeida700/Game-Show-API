package com.matheus.demo.controllers;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.matheus.demo.entities.Game;
import com.matheus.demo.services.GameService;

@RestController
@RequestMapping("/games")
public class GameController {
	
	private final GameService gameService;
	
	@Autowired
	public GameController(GameService gameService) {
		this.gameService = gameService;
	}
	@GetMapping("/home")
	public String paginaInicial() {
		return "index";
	}
	
	private void convertThumbnailToBase64(Game game) {
        if (game.getThumbnail() != null) {
            String base64Image = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(game.getThumbnail());
            game.setThumbnail(base64Image.getBytes());
        }
    }
	
	@GetMapping("/{id}")
    public ResponseEntity<Game> fetchGameById(@PathVariable Long id) {
        Game game = gameService.getGameById(id);

        if (game != null) {
            convertThumbnailToBase64(game);
            return ResponseEntity.ok(game);
        }
        return ResponseEntity.notFound().build();
    }
	
	@GetMapping
	public List<Game> fetchGetAllGames() {
	    List<Game> games = gameService.getAllGames();
	    
	    for (Game game : games) {
	        if (game.getThumbnail() != null) {
	            String base64Image = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(game.getThumbnail());
	            game.setThumbnail(base64Image.getBytes());
	        }
	    }
	    
	    return games;
	}
		
	@PostMapping("/create")
	public Game fetchCreateGame(@RequestParam("name") String name,
			@RequestParam("platform") String platform,
			@RequestParam("thumbnail") MultipartFile thumbnail,
			@RequestParam("price") double price,
			@RequestParam("category") String category
			) throws IOException {
		byte[] imageBytes = thumbnail.getBytes();
		Game game = new Game();
		game.setName(name);
		game.setPlatform(platform);
		game.setThumbnail(imageBytes);
		game.setPrice(price);
		game.setCategory(category);
		return gameService.createGame(game);
	}
	
	@PutMapping(value = "/{id}", consumes = { "multipart/form-data"})
	public Game fetchUpdateGameById(@PathVariable Long id, 
		@RequestPart("name") String name,
	    @RequestPart("platform") String platform,
	    @RequestPart(value = "thumbnail", required = false) MultipartFile thumbnail, 
	    @RequestPart("price") double price,
	    @RequestPart("category") String category){
	    Game updatedGame = new Game();
	    updatedGame.setName(name);
	    updatedGame.setPlatform(platform);
	    updatedGame.setPrice(price);
	    updatedGame.setCategory(category);
	    return gameService.updateGameById(id, updatedGame, thumbnail, price, category);
	}
	
	@DeleteMapping("/{id}")
	public void fetchDeleteGameById(@PathVariable Long id) {
		gameService.deleteGameById(id);
	}
}
