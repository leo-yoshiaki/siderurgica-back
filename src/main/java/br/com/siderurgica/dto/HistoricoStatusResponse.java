package br.com.siderurgica.dto;

import br.com.siderurgica.enums.StatusOrdem;

import java.time.LocalDateTime;

public class HistoricoStatusResponse {

    private Long id;
    private Long ordemId;
    private StatusOrdem statusAnterior;
    private StatusOrdem statusNovo;
    private LocalDateTime dataAlteracao;
    private String usuario;
    private String justificativa;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrdemId() {
        return ordemId;
    }

    public void setOrdemId(Long ordemId) {
        this.ordemId = ordemId;
    }

    public StatusOrdem getStatusAnterior() {
        return statusAnterior;
    }

    public void setStatusAnterior(StatusOrdem statusAnterior) {
        this.statusAnterior = statusAnterior;
    }

    public StatusOrdem getStatusNovo() {
        return statusNovo;
    }

    public void setStatusNovo(StatusOrdem statusNovo) {
        this.statusNovo = statusNovo;
    }

    public LocalDateTime getDataAlteracao() {
        return dataAlteracao;
    }

    public void setDataAlteracao(LocalDateTime dataAlteracao) {
        this.dataAlteracao = dataAlteracao;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }
}
