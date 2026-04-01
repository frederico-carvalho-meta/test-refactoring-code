package br.com.lojasrenner.isldevolution.request;

import lombok.*;

import java.io.Serializable;

@Getter
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrueVueReactivationRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String epc;

    private Long orderId;

    private String orderCode;

    private String storeCode;

    private String source;

    private String collaboratorUid;

    private String traceId;
}
