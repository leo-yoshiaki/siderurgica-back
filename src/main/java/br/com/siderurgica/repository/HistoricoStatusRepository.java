package br.com.siderurgica.repository;

import br.com.siderurgica.entity.HistoricoStatus;
import br.com.siderurgica.entity.OrdemProducao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoricoStatusRepository extends JpaRepository<HistoricoStatus, Long> {

    List<HistoricoStatus> findByOrdemOrderByDataAlteracaoDesc(OrdemProducao ordem);
}
