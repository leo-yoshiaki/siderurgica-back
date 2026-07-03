package br.com.siderurgica.service;

import br.com.siderurgica.dto.AlterarStatusRequest;
import br.com.siderurgica.dto.HistoricoStatusResponse;
import br.com.siderurgica.dto.OrdemProducaoRequest;
import br.com.siderurgica.dto.OrdemProducaoResponse;
import br.com.siderurgica.entity.HistoricoStatus;
import br.com.siderurgica.entity.OrdemProducao;
import br.com.siderurgica.enums.Severidade;
import br.com.siderurgica.enums.StatusOrdem;
import br.com.siderurgica.exception.ConflitoException;
import br.com.siderurgica.exception.RecursoNaoEncontradoException;
import br.com.siderurgica.exception.RegraNegocioException;
import br.com.siderurgica.mapper.HistoricoStatusMapper;
import br.com.siderurgica.mapper.OrdemProducaoMapper;
import br.com.siderurgica.repository.HistoricoStatusRepository;
import br.com.siderurgica.repository.OcorrenciaRepository;
import br.com.siderurgica.repository.OrdemProducaoRepository;
import br.com.siderurgica.validation.OrdemProducaoSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrdemProducaoService {

    private final OrdemProducaoRepository ordemRepository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final HistoricoStatusRepository historicoRepository;
    private final OrdemProducaoMapper mapper;
    private final HistoricoStatusMapper historicoMapper;

    public OrdemProducaoService(OrdemProducaoRepository ordemRepository,
                                OcorrenciaRepository ocorrenciaRepository,
                                HistoricoStatusRepository historicoRepository,
                                OrdemProducaoMapper mapper,
                                HistoricoStatusMapper historicoMapper) {
        this.ordemRepository = ordemRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.historicoRepository = historicoRepository;
        this.mapper = mapper;
        this.historicoMapper = historicoMapper;
    }

    @Transactional
    public OrdemProducaoResponse criar(OrdemProducaoRequest request) {
        if (ordemRepository.existsByNumeroOrdem(request.getNumeroOrdem())) {
            throw new ConflitoException("Numero da ordem ja cadastrado.");
        }
        OrdemProducao ordem = mapper.toEntity(request);
        return mapper.toResponse(ordemRepository.save(ordem));
    }

    @Transactional(readOnly = true)
    public Page<OrdemProducaoResponse> listar(String numeroOrdem,
                                              StatusOrdem status,
                                              String linhaProducao,
                                              LocalDate periodoInicio,
                                              LocalDate periodoFim,
                                              Pageable pageable) {
        return ordemRepository.findAll(
                OrdemProducaoSpecifications.comFiltros(numeroOrdem, status, linhaProducao, periodoInicio, periodoFim),
                pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public OrdemProducaoResponse buscarPorId(Long id) {
        return mapper.toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<HistoricoStatusResponse> listarHistorico(Long id) {
        OrdemProducao ordem = buscarEntidade(id);
        return historicoRepository.findByOrdemOrderByDataAlteracaoDesc(ordem)
                .stream()
                .map(historicoMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrdemProducaoResponse alterarStatus(Long id, AlterarStatusRequest request) {
        OrdemProducao ordem = buscarEntidade(id);
        StatusOrdem statusAnterior = ordem.getStatus();
        StatusOrdem novoStatus = request.getNovoStatus();

        validarRetornoParaProducao(statusAnterior, novoStatus, request.getJustificativa());
        validarConclusao(ordem, novoStatus);

        ordem.setStatus(novoStatus);
        OrdemProducao ordemSalva = ordemRepository.save(ordem);
        registrarHistorico(ordemSalva, statusAnterior, novoStatus, request);
        return mapper.toResponse(ordemSalva);
    }

    @Transactional(readOnly = true)
    public OrdemProducao buscarEntidade(Long id) {
        return ordemRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ordem de producao nao encontrada."));
    }

    private void validarRetornoParaProducao(StatusOrdem statusAnterior, StatusOrdem novoStatus, String justificativa) {
        boolean exigeJustificativa = (StatusOrdem.CONCLUIDA.equals(statusAnterior) || StatusOrdem.CANCELADA.equals(statusAnterior))
                && StatusOrdem.EM_PRODUCAO.equals(novoStatus);
        if (exigeJustificativa && (justificativa == null || justificativa.trim().isEmpty())) {
            throw new RegraNegocioException("Justificativa obrigatoria para retornar ordem concluida ou cancelada para producao.");
        }
    }

    private void validarConclusao(OrdemProducao ordem, StatusOrdem novoStatus) {
        if (StatusOrdem.CONCLUIDA.equals(novoStatus)
                && ocorrenciaRepository.existsByOrdemAndSeveridadeAndResolvidaFalse(ordem, Severidade.ALTA)) {
            throw new RegraNegocioException("A ordem possui ocorrencias de severidade alta nao resolvidas.");
        }
    }

    private void registrarHistorico(OrdemProducao ordem, StatusOrdem statusAnterior, StatusOrdem novoStatus, AlterarStatusRequest request) {
        HistoricoStatus historico = new HistoricoStatus();
        historico.setOrdem(ordem);
        historico.setStatusAnterior(statusAnterior);
        historico.setStatusNovo(novoStatus);
        historico.setUsuario(request.getUsuario());
        historico.setJustificativa(request.getJustificativa());
        historicoRepository.save(historico);
    }
}
