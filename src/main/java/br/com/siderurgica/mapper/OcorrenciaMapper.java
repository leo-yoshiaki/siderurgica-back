package br.com.siderurgica.mapper;

import br.com.siderurgica.dto.OcorrenciaRequest;
import br.com.siderurgica.dto.OcorrenciaResponse;
import br.com.siderurgica.entity.Ocorrencia;
import br.com.siderurgica.entity.OrdemProducao;
import org.springframework.stereotype.Component;

@Component
public class OcorrenciaMapper {

    public Ocorrencia toEntity(OcorrenciaRequest request, OrdemProducao ordem) {
        Ocorrencia ocorrencia = new Ocorrencia();
        ocorrencia.setOrdem(ordem);
        ocorrencia.setTipo(request.getTipo());
        ocorrencia.setDescricao(request.getDescricao());
        ocorrencia.setSeveridade(request.getSeveridade());
        ocorrencia.setResponsavel(request.getResponsavel());
        return ocorrencia;
    }

    public OcorrenciaResponse toResponse(Ocorrencia ocorrencia) {
        OcorrenciaResponse response = new OcorrenciaResponse();
        response.setId(ocorrencia.getId());
        response.setOrdemId(ocorrencia.getOrdem().getId());
        response.setTipo(ocorrencia.getTipo());
        response.setDescricao(ocorrencia.getDescricao());
        response.setSeveridade(ocorrencia.getSeveridade());
        response.setDataRegistro(ocorrencia.getDataRegistro());
        response.setResponsavel(ocorrencia.getResponsavel());
        response.setResolvida(ocorrencia.getResolvida());
        return response;
    }
}

