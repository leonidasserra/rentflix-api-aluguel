package com.rentflix.aluguel_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.rentflix.aluguel_service.dtos.PessoaDTO;



@FeignClient(name="pessoa-service", url="http://localhost:8081")
public interface PessoaClient {

	@GetMapping("/buscar/{id}")
	public ResponseEntity<PessoaDTO> buscarPessoaId(@PathVariable Long id);
	
}
