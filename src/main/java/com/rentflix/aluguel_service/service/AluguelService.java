package com.rentflix.aluguel_service.service;

import java.util.List;

import java.util.Set;

import com.rentflix.aluguel_service.entities.Aluguel;

public interface AluguelService {
	Aluguel findById(Long id);
    //List<Aluguel> findByName(String name);
	
    Aluguel criarAluguel(Aluguel aluguel);
    Aluguel finalizarAluguel(Long id);

	List<Aluguel> buscarPorNomePessoa(String nome);
	List<Aluguel> buscarPorIdFilme(Long id);
//	String deleteById(Long id);
//	List<Aluguel> buscarPorNomePessoa(String nome);
//	boolean existsById(Long id);
//	List<Aluguel> buscarPorTituloFilme(String titulo);

}
