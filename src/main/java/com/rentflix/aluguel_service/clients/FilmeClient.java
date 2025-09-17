package com.rentflix.aluguel_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.rentflix.aluguel_service.dtos.FilmeDTO;



@FeignClient(name="filme-service", url="http://localhost:8082")
public interface FilmeClient {

	@GetMapping("/buscar/{id}")
	public ResponseEntity<FilmeDTO> buscarFilmeId(@PathVariable Long id);
	
	
}
