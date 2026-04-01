package br.com.lojasrenner.isldevolution.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Builder
@Getter
public class DevolutionRetireResponse {

    private List<OrderDevolutionRetireResponse> pedidos;

    @Builder
    @ToString(of = "numeroPedido")
    @Getter
    public static class OrderDevolutionRetireResponse {
        private String numeroPedido;
        private String nomeCliente;
        private String sobrenomeCliente;
        private String nomeLoja;
        private String agrupadorPedido;
        private String origemPedido;
        @JsonFormat(pattern = "dd/MM/yyyy")
        private LocalDate dataExpiracao;
        private String nsu;
        private String pdv;
        private String codigoLoja;
        private String documentoCliente;
        private Date dataFaturamento;
    }
}