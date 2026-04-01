package br.com.lojasrenner.isldevolution.request;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@ToString(of = "orderCode")
@Getter
@Builder
public class ConfirmDevolutionOrderRequest {

    private String collaboratorUid;
    private Long storeCode;
    private String orderCode;
    private LocalDateTime currentDate;
    private String locale;
    private String source;
    private boolean notFound;

    private static ConfirmDevolutionOrderRequest from(ConfirmDevolutionRequest request, String locale, Long storeCode, String collaboratorUid) {
        return ConfirmDevolutionOrderRequest.builder()
            .orderCode(request.getOrderCode())
            .source(request.getSource())
            .locale(locale)
            .storeCode(storeCode)
            .collaboratorUid(collaboratorUid)
            .currentDate(LocalDateTime.now())
            .notFound(request.isNotFound())
            .build();
    }

    public static List<ConfirmDevolutionOrderRequest> from(
        List<ConfirmDevolutionRequest> requests, String locale, Long storeCode, String collaboratorUid) {
        return requests.stream().map(order ->
            from(order, locale, storeCode, collaboratorUid)).collect(Collectors.toList());
    }
}