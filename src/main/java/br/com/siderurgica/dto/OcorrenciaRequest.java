package br.com.siderurgica.dto;

import br.com.siderurgica.enums.Severidade;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class OcorrenciaRequest {

    @NotBlank
    @Size(max = 80)
    private String tipo;

    @NotBlank
    @Size(max = 1000)
    private String descricao;

    @NotNull
    private Severidade severidade;

    @NotBlank
    @Size(max = 120)
    private String responsavel;

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Severidade getSeveridade() {
        return severidade;
    }

    public void setSeveridade(Severidade severidade) {
        this.severidade = severidade;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(String responsavel) {
        this.responsavel = responsavel;
    }
}

