package br.com.siderurgica.service;

import br.com.siderurgica.dto.OcorrenciaRequest;
import br.com.siderurgica.dto.OcorrenciaResponse;
import br.com.siderurgica.entity.Ocorrencia;
import br.com.siderurgica.entity.OrdemProducao;
import br.com.siderurgica.exception.RecursoNaoEncontradoException;
import br.com.siderurgica.mapper.OcorrenciaMapper;
import br.com.siderurgica.repository.OcorrenciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OcorrenciaService {

    private final OcorrenciaRepository ocorrenciaRepository;
    private final OrdemProducaoService ordemService;
    private final OcorrenciaMapper mapper;

    public OcorrenciaService(OcorrenciaRepository ocorrenciaRepository,
                             OrdemProducaoService ordemService,
                             OcorrenciaMapper mapper) {
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.ordemService = ordemService;
        this.mapper = mapper;
    }

    @Transactional
    public OcorrenciaResponse cadastrar(Long ordemId, OcorrenciaRequest request) {
        OrdemProducao ordem = ordemService.buscarEntidade(ordemId);
        Ocorrencia ocorrencia = mapper.toEntity(request, ordem);
        return mapper.toResponse(ocorrenciaRepository.save(ocorrencia));
    }

    @Transactional(readOnly = true)
    public List<OcorrenciaResponse> listarPorOrdem(Long ordemId) {
        OrdemProducao ordem = ordemService.buscarEntidade(ordemId);
        return ocorrenciaRepository.findByOrdemOrderByDataRegistroDesc(ordem)
                .stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OcorrenciaResponse resolver(Long id) {
        Ocorrencia ocorrencia = ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrencia nao encontrada."));
        ocorrencia.setResolvida(true);
        return mapper.toResponse(ocorrenciaRepository.save(ocorrencia));
    }
}
