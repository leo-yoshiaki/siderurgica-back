package br.com.siderurgica.mapper;


import br.com.siderurgica.dto.OrdemProducaoRequest;
import br.com.siderurgica.dto.OrdemProducaoResponse;
import br.com.siderurgica.entity.OrdemProducao;
import org.springframework.stereotype.Component;

@Component
public class OrdemProducaoMapper {

    public OrdemProducao toEntity(OrdemProducaoRequest request) {
        OrdemProducao ordem = new OrdemProducao();
        ordem.setNumeroOrdem(request.getNumeroOrdem());
        ordem.setProduto(request.getProduto());
        ordem.setLinhaProducao(request.getLinhaProducao());
        ordem.setQuantidadeToneladas(request.getQuantidadeToneladas());
        ordem.setStatus(request.getStatus());
        ordem.setPrioridade(request.getPrioridade());
        ordem.setDataPrevistaConclusao(request.getDataPrevistaConclusao());

        return ordem;
    }

    public OrdemProducaoResponse toResponse(OrdemProducao ordem) {
        OrdemProducaoResponse response = new OrdemProducaoResponse();
        response.setId(ordem.getId());
        response.setNumeroOrdem(ordem.getNumeroOrdem());
        response.setProduto(ordem.getProduto());
        response.setLinhaProducao(ordem.getLinhaProducao());
        response.setQuantidadeToneladas(ordem.getQuantidadeToneladas());
        response.setStatus(ordem.getStatus());
        response.setPrioridade(ordem.getPrioridade());
        response.setDataCriacao(ordem.getDataCriacao());
        response.setDataPrevistaConclusao(ordem.getDataPrevistaConclusao());

        return response;
    }
}

