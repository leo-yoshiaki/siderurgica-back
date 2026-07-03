package br.com.siderurgica.repository;

import br.com.siderurgica.entity.Ocorrencia;
import br.com.siderurgica.entity.OrdemProducao;
import br.com.siderurgica.enums.Severidade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {

    boolean existsByOrdemAndSeveridadeAndResolvidaFalse(OrdemProducao ordem, Severidade severidade);

    List<Ocorrencia> findByOrdemOrderByDataRegistroDesc(OrdemProducao ordem);
}
