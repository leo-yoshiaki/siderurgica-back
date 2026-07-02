package br.com.siderurgica.validation;

import br.com.siderurgica.entity.OrdemProducao;
import br.com.siderurgica.enums.StatusOrdem;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class OrdemProducaoSpecifications {

    private OrdemProducaoSpecifications() {
    }

    public static Specification<OrdemProducao> comFiltros(
            final String numeroOrdem,
            final StatusOrdem status,
            final String linhaProducao,
            final LocalDate periodoInicio,
            final LocalDate periodoFim) {

        return functionRoot(numeroOrdem, status, linhaProducao, periodoInicio, periodoFim);
    }

    private static Specification<OrdemProducao> functionRoot(
            final String numeroOrdem,
            final StatusOrdem status,
            final String linhaProducao,
            final LocalDate periodoInicio,
            final LocalDate periodoFim) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();

            if (numeroOrdem != null && !numeroOrdem.trim().isEmpty()) {
                predicates.add(builder.equal(root.get("numeroOrdem"), numeroOrdem.trim()));
            }
            if (status != null) {
                predicates.add(builder.equal(root.get("status"), status));
            }
            if (linhaProducao != null && !linhaProducao.trim().isEmpty()) {
                predicates.add(builder.equal(builder.lower(root.get("linhaProducao")), linhaProducao.trim().toLowerCase()));
            }
            if (periodoInicio != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("dataCriacao"), periodoInicio.atStartOfDay()));
            }
            if (periodoFim != null) {
                LocalDateTime fimDoDia = periodoFim.plusDays(1).atStartOfDay().minusNanos(1);
                predicates.add(builder.lessThanOrEqualTo(root.get("dataCriacao"), fimDoDia));
            }

            return builder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
    }
}
