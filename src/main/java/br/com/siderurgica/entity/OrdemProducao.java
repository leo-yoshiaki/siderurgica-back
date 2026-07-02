package br.com.siderurgica.entity;

import br.com.siderurgica.enums.Prioridade;
import br.com.siderurgica.enums.StatusOrdem;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ORDENS_PRODUCAO")
public class OrdemProducao {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_ORDENS_PRODUCAO")
    @SequenceGenerator(name = "SEQ_ORDENS_PRODUCAO", sequenceName = "SEQ_ORDENS_PRODUCAO", allocationSize = 1)
    private Long id;

    @Column(name = "NUMERO_ORDEM", nullable = false, unique = true, length = 50)
    private String numeroOrdem;

    @Column(name = "PRODUTO", nullable = false, length = 120)
    private String produto;

    @Column(name = "LINHA_PRODUCAO", nullable = false, length = 80)
    private String linhaProducao;

    @Column(name = "QUANTIDADE_TONELADAS", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidadeToneladas;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private StatusOrdem status;

    @Enumerated(EnumType.STRING)
    @Column(name = "PRIORIDADE", nullable = false, length = 10)
    private Prioridade prioridade;

    @Column(name = "DATA_CRIACAO", nullable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "DATA_PREVISTA_CONCLUSAO")
    private LocalDate dataPrevistaConclusao;

    @PrePersist
    public void prePersist() {
        if (dataCriacao == null) {
            dataCriacao = LocalDateTime.now();
        }
        if (status == null) {
            status = StatusOrdem.EM_PRODUCAO;
        }
    }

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

