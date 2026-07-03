package br.com.siderurgica.mapper;

import br.com.siderurgica.dto.HistoricoStatusResponse;
import br.com.siderurgica.entity.HistoricoStatus;
import org.springframework.stereotype.Component;

@Component
public class HistoricoStatusMapper {

    public HistoricoStatusResponse toResponse(HistoricoStatus historico) {
        HistoricoStatusResponse response = new HistoricoStatusResponse();
        response.setId(historico.getId());
        response.setOrdemId(historico.getOrdem().getId());
        response.setStatusAnterior(historico.getStatusAnterior());
        response.setStatusNovo(historico.getStatusNovo());
        response.setDataAlteracao(historico.getDataAlteracao());
        response.setUsuario(historico.getUsuario());
        response.setJustificativa(historico.getJustificativa());
        return response;
    }
}
