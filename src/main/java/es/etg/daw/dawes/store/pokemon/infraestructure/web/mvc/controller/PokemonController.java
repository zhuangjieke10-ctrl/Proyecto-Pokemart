package es.etg.daw.dawes.store.pokemon.infraestructure.web.mvc.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import es.etg.daw.dawes.store.pokemon.application.command.CreatePokemonCommand;
import es.etg.daw.dawes.store.pokemon.application.command.EditPokemonCommand;
import es.etg.daw.dawes.store.pokemon.application.service.CreatePokemonService;
import es.etg.daw.dawes.store.pokemon.application.service.DeletePokemonService;
import es.etg.daw.dawes.store.pokemon.application.service.EditPokemonService;
import es.etg.daw.dawes.store.pokemon.application.service.ListPokemonService;
import es.etg.daw.dawes.store.pokemon.domain.model.Pokemon;
import es.etg.daw.dawes.store.pokemon.infraestructure.mapper.PokemonMapper;
import es.etg.daw.dawes.store.pokemon.infraestructure.web.mvc.dto.PokemonRequest;
import es.etg.daw.dawes.store.pokemon.infraestructure.web.mvc.dto.PokemonResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController  
@RequestMapping ("/api/v1/pokemons")
@RequiredArgsConstructor 

public class PokemonController {

    private final CreatePokemonService createPokemonService;
    private final ListPokemonService listPokemonService;
    private final DeletePokemonService deletePokemonService;
    private final EditPokemonService editPokemonService;

    private final PokemonMapper pokemonMapper;
    
  @GetMapping
  public ResponseEntity<List<PokemonResponse>> allPokemon() {
      List<PokemonResponse> pokemons = listPokemonService.listarPokemons()
              .stream()
              .map(pokemonMapper::toResponse)
              .toList();
      return ResponseEntity.ok(pokemons);
  }

  @PostMapping
  public ResponseEntity<PokemonResponse> createPokemon(
          @Valid @RequestBody PokemonRequest request) {

      CreatePokemonCommand comando = pokemonMapper.toCommand(request);
      Pokemon pokemon = createPokemonService.createPokemon(comando);
      PokemonResponse response = pokemonMapper.toResponse(pokemon);

      URI location = ServletUriComponentsBuilder
              .fromCurrentRequest()
              .path("/{id}")
              .buildAndExpand(pokemon.getId())
              .toUri();

      return ResponseEntity.created(location).body(response);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deletePokemon(@PathVariable int id) {
      deletePokemonService.delete(id);
      return ResponseEntity.noContent().build();
  }

  @PutMapping("/{id}")
  public ResponseEntity<PokemonResponse> editPokemon(
          @PathVariable int id,
          @Valid @RequestBody PokemonRequest pokemonRequest) {

      EditPokemonCommand comando = pokemonMapper.toCommand(id, pokemonRequest);
      Pokemon pokemon = editPokemonService.update(comando);
      return ResponseEntity.ok(pokemonMapper.toResponse(pokemon));
  }
}