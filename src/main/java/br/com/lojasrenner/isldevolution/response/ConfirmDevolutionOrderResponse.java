package br.com.lojasrenner.isldevolution.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmDevolutionOrderResponse {

    private String orderCode;
    private String source;
    private boolean success;
    private String message;
    private String trueVueResult;

    public static ConfirmDevolutionOrderResponse success(String orderCode, String source, String trueVueResult) {
        return ConfirmDevolutionOrderResponse.builder()
            .orderCode(orderCode)
            .source(source)
            .success(true)
            .message("Devolução confirmada e localização atualizada no TrueVUE com sucesso")
            .trueVueResult(trueVueResult)
            .build();
    }

    public static ConfirmDevolutionOrderResponse error(String orderCode, String source, String errorMessage) {
        return ConfirmDevolutionOrderResponse.builder()
            .orderCode(orderCode)
            .source(source)
            .success(false)
            .message(errorMessage)
            .build();
    }
}
