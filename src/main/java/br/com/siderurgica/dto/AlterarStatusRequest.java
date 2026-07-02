package br.com.siderurgica.dto;

import br.com.siderurgica.enums.StatusOrdem;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class AlterarStatusRequest {

    @NotNull
    private StatusOrdem novoStatus;

    @NotBlank
    @Size(max = 120)
    private String usuario;

    @Size(max = 1000)
    private String justificativa;

    public StatusOrdem getNovoStatus() {
        return novoStatus;
    }

    public void setNovoStatus(StatusOrdem novoStatus) {
        this.novoStatus = novoStatus;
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

