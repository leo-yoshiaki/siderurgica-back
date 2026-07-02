package br.com.siderurgica.repository;

import br.com.siderurgica.entity.OrdemProducao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface OrdemProducaoRepository extends JpaRepository<OrdemProducao, Long>, JpaSpecificationExecutor<OrdemProducao> {

    boolean existsByNumeroOrdem(String numeroOrdem);

    Optional<OrdemProducao> findByNumeroOrdem(String numeroOrdem);
}
