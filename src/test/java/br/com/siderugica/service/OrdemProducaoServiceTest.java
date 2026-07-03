package br.com.siderugica.service;

import br.com.siderurgica.dto.AlterarStatusRequest;
import br.com.siderurgica.dto.OrdemProducaoRequest;
import br.com.siderurgica.entity.HistoricoStatus;
import br.com.siderurgica.entity.OrdemProducao;
import br.com.siderurgica.enums.Prioridade;
import br.com.siderurgica.enums.Severidade;
import br.com.siderurgica.enums.StatusOrdem;
import br.com.siderurgica.exception.ConflitoException;
import br.com.siderurgica.exception.RegraNegocioException;
import br.com.siderurgica.mapper.HistoricoStatusMapper;
import br.com.siderurgica.mapper.OrdemProducaoMapper;
import br.com.siderurgica.repository.HistoricoStatusRepository;
import br.com.siderurgica.repository.OcorrenciaRepository;
import br.com.siderurgica.repository.OrdemProducaoRepository;
import br.com.siderurgica.service.OrdemProducaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdemProducaoServiceTest {

    @Mock
    private OrdemProducaoRepository ordemRepository;

    @Mock
    private OcorrenciaRepository ocorrenciaRepository;

    @Mock
    private HistoricoStatusRepository historicoRepository;

    private OrdemProducaoService service;

    @BeforeEach
    void setUp() {
        service = new OrdemProducaoService(
                ordemRepository,
                ocorrenciaRepository,
                historicoRepository,
                new OrdemProducaoMapper(),
                new HistoricoStatusMapper());
    }

    @Test
    void deveRejeitarNumeroOrdemDuplicado() {
        OrdemProducaoRequest request = novaOrdemRequest();
        when(ordemRepository.existsByNumeroOrdem("OP-001")).thenReturn(true);

        assertThrows(ConflitoException.class, () -> service.criar(request));

        verify(ordemRepository, never()).save(any(OrdemProducao.class));
    }

    @Test
    void deveAlterarStatusEGerarHistorico() {
        OrdemProducao ordem = ordem(StatusOrdem.EM_PRODUCAO);
        AlterarStatusRequest request = alterarStatus(StatusOrdem.CANCELADA, "ana", null);
        when(ordemRepository.findById(1L)).thenReturn(Optional.of(ordem));
        when(ordemRepository.save(any(OrdemProducao.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.alterarStatus(1L, request);

        assertEquals(StatusOrdem.CANCELADA, ordem.getStatus());
        verify(historicoRepository).save(any());
    }

    @Test
    void deveExigirJustificativaParaRetornarConcluidaParaProducao() {
        OrdemProducao ordem = ordem(StatusOrdem.CONCLUIDA);
        when(ordemRepository.findById(1L)).thenReturn(Optional.of(ordem));

        assertThrows(RegraNegocioException.class,
                () -> service.alterarStatus(1L, alterarStatus(StatusOrdem.EM_PRODUCAO, "ana", " ")));

        verify(ordemRepository, never()).save(any(OrdemProducao.class));
        verify(historicoRepository, never()).save(any());
    }

    @Test
    void deveBloquearConclusaoComOcorrenciaAltaPendente() {
        OrdemProducao ordem = ordem(StatusOrdem.EM_PRODUCAO);
        when(ordemRepository.findById(1L)).thenReturn(Optional.of(ordem));
        when(ocorrenciaRepository.existsByOrdemAndSeveridadeAndResolvidaFalse(ordem, Severidade.ALTA)).thenReturn(true);

        assertThrows(RegraNegocioException.class,
                () -> service.alterarStatus(1L, alterarStatus(StatusOrdem.CONCLUIDA, "ana", null)));

        verify(ordemRepository, never()).save(any(OrdemProducao.class));
    }

    @Test
    void deveGuardarDadosDoHistoricoAoAlterarStatus() {
        OrdemProducao ordem = ordem(StatusOrdem.CANCELADA);
        AlterarStatusRequest request = alterarStatus(StatusOrdem.EM_PRODUCAO, "ana", "Retrabalho autorizado");
        ArgumentCaptor<HistoricoStatus> historicoCaptor =
                ArgumentCaptor.forClass(HistoricoStatus.class);
        when(ordemRepository.findById(1L)).thenReturn(Optional.of(ordem));
        when(ordemRepository.save(any(OrdemProducao.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.alterarStatus(1L, request);

        verify(historicoRepository).save(historicoCaptor.capture());
        assertEquals(StatusOrdem.CANCELADA, historicoCaptor.getValue().getStatusAnterior());
        assertEquals(StatusOrdem.EM_PRODUCAO, historicoCaptor.getValue().getStatusNovo());
        assertEquals("ana", historicoCaptor.getValue().getUsuario());
        assertEquals("Retrabalho autorizado", historicoCaptor.getValue().getJustificativa());
    }

    @Test
    void deveListarHistoricoDaOrdem() {
        OrdemProducao ordem = ordem(StatusOrdem.CONCLUIDA);
        HistoricoStatus historico = new HistoricoStatus();
        historico.setId(20L);
        historico.setOrdem(ordem);
        historico.setStatusAnterior(StatusOrdem.EM_PRODUCAO);
        historico.setStatusNovo(StatusOrdem.CONCLUIDA);
        historico.setUsuario("ana");
        historico.prePersist();
        when(ordemRepository.findById(1L)).thenReturn(Optional.of(ordem));
        when(historicoRepository.findByOrdemOrderByDataAlteracaoDesc(ordem))
                .thenReturn(Collections.singletonList(historico));

        assertEquals(20L, service.listarHistorico(1L).get(0).getId());
    }

    private OrdemProducaoRequest novaOrdemRequest() {
        OrdemProducaoRequest request = new OrdemProducaoRequest();
        request.setNumeroOrdem("OP-001");
        request.setProduto("Bobina");
        request.setLinhaProducao("L1");
        request.setQuantidadeToneladas(new BigDecimal("10.5"));
        request.setPrioridade(Prioridade.ALTA);

        return request;
    }

    private OrdemProducao ordem(StatusOrdem status) {
        OrdemProducao ordem = new OrdemProducao();
        ordem.setId(1L);
        ordem.setNumeroOrdem("OP-001");
        ordem.setProduto("Bobina");
        ordem.setLinhaProducao("L1");
        ordem.setQuantidadeToneladas(new BigDecimal("10.5"));
        ordem.setPrioridade(Prioridade.ALTA);
        ordem.setStatus(status);

        return ordem;
    }

    private AlterarStatusRequest alterarStatus(StatusOrdem status, String usuario, String justificativa) {
        AlterarStatusRequest request = new AlterarStatusRequest();
        request.setNovoStatus(status);
        request.setUsuario(usuario);
        request.setJustificativa(justificativa);
        
        return request;
    }
}
