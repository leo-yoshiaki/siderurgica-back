package br.com.siderurgica.controller;

import br.com.siderurgica.dto.ErrorResponse;
import br.com.siderurgica.dto.OcorrenciaResponse;
import br.com.siderurgica.service.OcorrenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ocorrencias")
@Tag(name = "Ocorrencias", description = "Operacoes para tratamento de ocorrencias de producao.")
public class OcorrenciaController {

    private final OcorrenciaService ocorrenciaService;

    public OcorrenciaController(OcorrenciaService ocorrenciaService) {
        this.ocorrenciaService = ocorrenciaService;
    }

    @PutMapping("/{id}/resolver")
    @Operation(
            summary = "Resolver ocorrencia",
            description = "Marca uma ocorrencia como resolvida.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Ocorrencia resolvida"),
                    @ApiResponse(responseCode = "404", description = "Ocorrencia nao encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public OcorrenciaResponse resolver(@PathVariable Long id) {
        return ocorrenciaService.resolver(id);
    }
}
