package br.com.siderurgica.controller;

import br.com.siderurgica.dto.AlterarStatusRequest;
import br.com.siderurgica.dto.ErrorResponse;
import br.com.siderurgica.dto.HistoricoStatusResponse;
import br.com.siderurgica.dto.OcorrenciaRequest;
import br.com.siderurgica.dto.OcorrenciaResponse;
import br.com.siderurgica.dto.OrdemProducaoRequest;
import br.com.siderurgica.dto.OrdemProducaoResponse;
import br.com.siderurgica.enums.StatusOrdem;
import br.com.siderurgica.service.OcorrenciaService;
import br.com.siderurgica.service.OrdemProducaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/ordens")
@Tag(name = "Ordens de Producao", description = "Operacoes para acompanhar ordens de producao de bobinas de aco.")
public class OrdemProducaoController {

    private final OrdemProducaoService ordemService;
    private final OcorrenciaService ocorrenciaService;

    public OrdemProducaoController(OrdemProducaoService ordemService, OcorrenciaService ocorrenciaService) {
        this.ordemService = ordemService;
        this.ocorrenciaService = ocorrenciaService;
    }

    @PostMapping
    @Operation(
            summary = "Criar ordem de producao",
            description = "Cadastra uma nova ordem de producao. O numero da ordem deve ser unico.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = "{\"numeroOrdem\":\"OP-2026-0001\",\"produto\":\"Bobina laminada a quente\",\"linhaProducao\":\"Laminacao 1\",\"quantidadeToneladas\":120.5,\"prioridade\":\"ALTA\",\"dataPrevistaConclusao\":\"2026-07-10\"}"))),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Ordem criada"),
                    @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "409", description = "Numero de ordem duplicado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<OrdemProducaoResponse> criar(@Valid @RequestBody OrdemProducaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordemService.criar(request));
    }

    @GetMapping
    @Operation(
            summary = "Listar ordens de producao",
            description = "Lista ordens com paginacao e filtros opcionais por numero, status, linha e periodo de criacao.",
            responses = @ApiResponse(responseCode = "200", description = "Listagem paginada"))
    public Page<OrdemProducaoResponse> listar(
            @Parameter(description = "Numero exato da ordem", example = "OP-2026-0001")
            @RequestParam(required = false) String numeroOrdem,
            @Parameter(description = "Status da ordem", example = "EM_PRODUCAO")
            @RequestParam(required = false) StatusOrdem status,
            @Parameter(description = "Linha de producao", example = "Laminacao 1")
            @RequestParam(required = false) String linhaProducao,
            @Parameter(description = "Inicio do periodo de criacao", example = "2026-07-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodoInicio,
            @Parameter(description = "Fim do periodo de criacao", example = "2026-07-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodoFim,
            @PageableDefault(size = 20) Pageable pageable) {
        return ordemService.listar(numeroOrdem, status, linhaProducao, periodoInicio, periodoFim, pageable);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Consultar ordem de producao",
            description = "Consulta uma ordem pelo identificador.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Ordem encontrada"),
                    @ApiResponse(responseCode = "404", description = "Ordem nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public OrdemProducaoResponse buscarPorId(@PathVariable Long id) {
        return ordemService.buscarPorId(id);
    }

    @GetMapping("/{id}/ocorrencias")
    @Operation(
            summary = "Listar ocorrencias da ordem",
            description = "Lista as ocorrencias vinculadas a uma ordem de producao.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Ocorrencias encontradas"),
                    @ApiResponse(responseCode = "404", description = "Ordem nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public List<OcorrenciaResponse> listarOcorrencias(@PathVariable Long id) {
        return ocorrenciaService.listarPorOrdem(id);
    }

    @GetMapping("/{id}/historico")
    @Operation(
            summary = "Listar historico da ordem",
            description = "Lista o historico de alteracoes de status vinculado a uma ordem de producao.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Historico encontrado"),
                    @ApiResponse(responseCode = "404", description = "Ordem nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public List<HistoricoStatusResponse> listarHistorico(@PathVariable Long id) {
        return ordemService.listarHistorico(id);
    }

    @PutMapping("/{id}/status")
    @Operation(
            summary = "Alterar status da ordem",
            description = "Altera o status e registra historico. Retorno para producao a partir de ordem concluida ou cancelada exige justificativa.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = "{\"novoStatus\":\"EM_PRODUCAO\",\"usuario\":\"maria.silva\",\"justificativa\":\"Retrabalho aprovado pela qualidade\"}"))),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Status alterado"),
                    @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Ordem nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "422", description = "Regra de negocio violada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public OrdemProducaoResponse alterarStatus(@PathVariable Long id, @Valid @RequestBody AlterarStatusRequest request) {
        return ordemService.alterarStatus(id, request);
    }

    @PostMapping("/{id}/ocorrencias")
    @Operation(
            summary = "Cadastrar ocorrencia",
            description = "Registra uma ocorrencia vinculada a uma ordem de producao.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(examples = @ExampleObject(value = "{\"tipo\":\"QUALIDADE\",\"descricao\":\"Trinca identificada na borda da bobina\",\"severidade\":\"ALTA\",\"responsavel\":\"joao.souza\"}"))),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Ocorrencia criada"),
                    @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Ordem nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<OcorrenciaResponse> cadastrarOcorrencia(@PathVariable Long id,
                                                                  @Valid @RequestBody OcorrenciaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ocorrenciaService.cadastrar(id, request));
    }
}
