package br.com.siderurgica.dto;

import br.com.siderurgica.enums.Prioridade;
import br.com.siderurgica.enums.StatusOrdem;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public class OrdemProducaoRequest {

    @NotBlank
    @Size(max = 50)
    private String numeroOrdem;

    @NotBlank
    @Size(max = 120)
    private String produto;

    @NotBlank
    @Size(max = 80)
    private String linhaProducao;

    @NotNull
    @Positive
    private BigDecimal quantidadeToneladas;

    private StatusOrdem status;

    @NotNull
    private Prioridade prioridade;

    private LocalDate dataPrevistaConclusao;

    public String getNumeroOrdem() {
        return numeroOrdem;
    }

    public void setNumeroOrdem(String numeroOrdem) {
        this.numeroOrdem = numeroOrdem;
    }

    public String getProduto() {
        return produto;
    }

    public void setProduto(String produto) {
        this.produto = produto;
    }

    public String getLinhaProducao() {
        return linhaProducao;
    }

    public void setLinhaProducao(String linhaProducao) {
        this.linhaProducao = linhaProducao;
    }

    public BigDecimal getQuantidadeToneladas() {
        return quantidadeToneladas;
    }

    public void setQuantidadeToneladas(BigDecimal quantidadeToneladas) {
        this.quantidadeToneladas = quantidadeToneladas;
    }

    public StatusOrdem getStatus() {
        return status;
    }

    public void setStatus(StatusOrdem status) {
        this.status = status;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(Prioridade prioridade) {
        this.prioridade = prioridade;
    }

    public LocalDate getDataPrevistaConclusao() {
        return dataPrevistaConclusao;
    }

    public void setDataPrevistaConclusao(LocalDate dataPrevistaConclusao) {
        this.dataPrevistaConclusao = dataPrevistaConclusao;
    }
}

