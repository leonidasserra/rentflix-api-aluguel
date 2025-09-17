package com.rentflix.aluguel_service.service.impl;


import java.lang.System.Logger;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.rentflix.aluguel_service.clients.FilmeClient;
import com.rentflix.aluguel_service.clients.PessoaClient;
import com.rentflix.aluguel_service.dtos.FilmeDTO;
import com.rentflix.aluguel_service.dtos.PessoaDTO;
import com.rentflix.aluguel_service.entities.Aluguel;
import com.rentflix.aluguel_service.exceptions.BadRequestAlertException;
import com.rentflix.aluguel_service.repositories.AluguelRepository;
import com.rentflix.aluguel_service.service.AluguelService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public /*abstract*/ class AluguelServiceImpl implements AluguelService {

	@Autowired
	private FilmeClient filmeClient;
	
	@Autowired
	private PessoaClient pessoaClient;
	
    @Autowired
    private AluguelRepository aluguelRepository;

    
    @Override
    public Aluguel findById(Long id) {
        return aluguelRepository.findById(id)
                .orElseThrow(() -> new BadRequestAlertException("Entity not found", "aluguel", "idnotfound"));
    }
    
    //=======================================================
    
    @Override
    public List<Aluguel> buscarPorNomePessoa(String nome) {
    	List<Aluguel> aluguelResposta = aluguelRepository.buscarPorNomePessoa(nome);
    	
    	if(aluguelResposta.isEmpty()) {
    		throw new BadRequestAlertException("Entity not found", "aluguel", "namenotfound");
    	   
    	}
    	
        return aluguelResposta;
 }





  //READEQUAR CRIAR ALUGUEL
    @Override
    public Aluguel criarAluguel(Aluguel aluguel) {
        if (aluguel.getValorAluguel() != null && aluguel.getDataAluguel() != null) {
            Aluguel aluguelResposta = new Aluguel();
            aluguelResposta.setValorAluguel(aluguel.getValorAluguel());
            aluguelResposta.setDataAluguel(aluguel.getDataAluguel());
            aluguelResposta.setDevolucaoPrevista(aluguel.getDataAluguel().plusDays(30));
            aluguelResposta.setStatus("Ativo");
//            
            // 1. Extrair os IDs dos filmes recebidos
            Set<Long> filmeIds = new HashSet<>();
            for (Long f : aluguel.getFilmes()) {
                if(filmeClient.buscarFilmeId(f)==null) {
                	throw new BadRequestAlertException("Filme não encontrado or client error", "filme", "notfound");
                }
            }
//           film
            // 2. Buscar os filmes completos do banco
//            Set<Filme> filmes = filmeService.findByIdList(filmeIds);
//            System.out.println("filme:"+filmes);  
//            
            if(aluguel.getPessoaId()!=null  && aluguel.getFilmes()!=null ) {
            	ResponseEntity<PessoaDTO> pessoaResponse = pessoaClient.buscarPessoaId(aluguel.getPessoaId());
            	if (!pessoaResponse.getStatusCode().is2xxSuccessful() || pessoaResponse.getBody() == null) {
            	    throw new BadRequestAlertException("Pessoa não encontrada", "pessoa", "notfound");
            	}
            	PessoaDTO pessoa = pessoaResponse.getBody();
            	System.out.println("Pessoa: " + pessoa);
            	aluguelResposta.setPessoaId(aluguel.getPessoaId());
            	}
//            	//System.out.println("Pessoa: " + aluguelResposta.getPessoa());
//            	
            	for (Filme f : filmes) {
            		// Verificar se há estoque
                    if (f.getQuantidadeEstoque() <= 0) {
                        throw new BadRequestAlertException("Filme sem estoque disponível", "filme", "estoquezerado");
                    }
                }
           

            	
            aluguelResposta.setFilmes(filmeIds);
            
            for (Long f : filmeIds) {
            //Decrescimo no Estoque
            f.setQuantidadeEstoque(f.getQuantidadeEstoque()-1);
            filmeService.salvarFilme(f);
            }

            

            return aluguelRepository.save(aluguelResposta);
        }
//
        throw new BadRequestAlertException("Dados incompletos para criar aluguel", "aluguel", "dadosinvalidos");
    	

    }


	@Override
	public Aluguel finalizarAluguel(Long id) {
			Aluguel aluguelResposta =  aluguelRepository.findById(id) 
					.orElseThrow(() -> new EntityNotFoundException("Aluguel não encontrado"));
;
			aluguelResposta.setStatus("Finalizado");
			
			Set<Filme> filmes =aluguelResposta.getFilmes();
			for (Filme f : filmes) {
				f.setQuantidadeEstoque(f.getQuantidadeEstoque()+1);
			}
			return aluguelRepository.save(aluguelResposta);
		
	}
	
	@Override
	public List<Aluguel> buscarPorIdFilme(Long id) {
		
		return aluguelRepository.buscarPorIdFilme(id);
	}







	
	
}
