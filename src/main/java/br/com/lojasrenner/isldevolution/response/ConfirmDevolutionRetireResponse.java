package br.com.lojasrenner.isldevolution.response;

import lombok.Getter;
import lombok.ToString;

import java.util.List;

@ToString
@Getter
public class ConfirmDevolutionRetireResponse {

    private List<DevolutionRetireResponse.OrderDevolutionRetireResponse> pedidosSucesso;
    private List<DevolutionRetireResponse.OrderDevolutionRetireResponse> pedidosErro;
}