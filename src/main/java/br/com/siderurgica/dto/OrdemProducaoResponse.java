package br.com.siderurgica.dto;

import br.com.siderurgica.enums.Prioridade;
import br.com.siderurgica.enums.StatusOrdem;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class OrdemProducaoResponse {

    private Long id;
    private String numeroOrdem;
    private String produto;
    private String linhaProducao;
    private BigDecimal quantidadeToneladas;
    private StatusOrdem status;
    private Prioridade prioridade;
    private LocalDateTime dataCriacao;
    private LocalDate dataPrevistaConclusao;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public LocalDate getDataPrevistaConclusao() {
        return dataPrevistaConclusao;
    }

    public void setDataPrevistaConclusao(LocalDate dataPrevistaConclusao) {
        this.dataPrevistaConclusao = dataPrevistaConclusao;
    }
}

