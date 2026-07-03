package br.com.siderugica.service;

import br.com.siderurgica.dto.OcorrenciaRequest;
import br.com.siderurgica.entity.Ocorrencia;
import br.com.siderurgica.entity.OrdemProducao;
import br.com.siderurgica.enums.Prioridade;
import br.com.siderurgica.enums.Severidade;
import br.com.siderurgica.enums.StatusOrdem;
import br.com.siderurgica.mapper.OcorrenciaMapper;
import br.com.siderurgica.repository.OcorrenciaRepository;
import br.com.siderurgica.service.OcorrenciaService;
import br.com.siderurgica.service.OrdemProducaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OcorrenciaServiceTest {

    @Mock
    private OcorrenciaRepository ocorrenciaRepository;

    @Mock
    private OrdemProducaoService ordemService;

    private OcorrenciaService service;

    @BeforeEach
    void setUp() {
        service = new OcorrenciaService(ocorrenciaRepository, ordemService, new OcorrenciaMapper());
    }

    @Test
    void deveCadastrarOcorrenciaVinculadaAOrdem() {
        OrdemProducao ordem = ordem();
        when(ordemService.buscarEntidade(1L)).thenReturn(ordem);
        when(ocorrenciaRepository.save(any(Ocorrencia.class))).thenAnswer(invocation -> {
            Ocorrencia ocorrencia = invocation.getArgument(0);
            ocorrencia.setId(10L);
            ocorrencia.prePersist();
            return ocorrencia;
        });

        assertEquals(10L, service.cadastrar(1L, novaOcorrenciaRequest()).getId());
    }

    @Test
    void deveResolverOcorrencia() {
        Ocorrencia ocorrencia = new Ocorrencia();
        ocorrencia.setId(10L);
        ocorrencia.setOrdem(ordem());
        ocorrencia.setTipo("QUALIDADE");
        ocorrencia.setDescricao("Trinca");
        ocorrencia.setSeveridade(Severidade.ALTA);
        ocorrencia.setResponsavel("ana");
        ocorrencia.setResolvida(false);
        ocorrencia.prePersist();
        when(ocorrenciaRepository.findById(10L)).thenReturn(Optional.of(ocorrencia));
        when(ocorrenciaRepository.save(any(Ocorrencia.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(Boolean.TRUE, service.resolver(10L).getResolvida());
    }

    @Test
    void deveListarOcorrenciasDaOrdem() {
        OrdemProducao ordem = ordem();
        Ocorrencia ocorrencia = new Ocorrencia();
        ocorrencia.setId(10L);
        ocorrencia.setOrdem(ordem);
        ocorrencia.setTipo("QUALIDADE");
        ocorrencia.setDescricao("Trinca");
        ocorrencia.setSeveridade(Severidade.ALTA);
        ocorrencia.setResponsavel("ana");
        ocorrencia.setResolvida(false);
        ocorrencia.prePersist();
        when(ordemService.buscarEntidade(1L)).thenReturn(ordem);
        when(ocorrenciaRepository.findByOrdemOrderByDataRegistroDesc(ordem))
                .thenReturn(Collections.singletonList(ocorrencia));

        assertEquals(10L, service.listarPorOrdem(1L).get(0).getId());
    }

    private OcorrenciaRequest novaOcorrenciaRequest() {
        OcorrenciaRequest request = new OcorrenciaRequest();
        request.setTipo("QUALIDADE");
        request.setDescricao("Trinca na borda");
        request.setSeveridade(Severidade.ALTA);
        request.setResponsavel("ana");
        return request;
    }

    private OrdemProducao ordem() {
        OrdemProducao ordem = new OrdemProducao();
        ordem.setId(1L);
        ordem.setNumeroOrdem("OP-001");
        ordem.setProduto("Bobina");
        ordem.setLinhaProducao("L1");
        ordem.setQuantidadeToneladas(new BigDecimal("10.5"));
        ordem.setPrioridade(Prioridade.ALTA);
        ordem.setStatus(StatusOrdem.EM_PRODUCAO);
        return ordem;
    }
}
