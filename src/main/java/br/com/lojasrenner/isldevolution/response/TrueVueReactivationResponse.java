package br.com.lojasrenner.isldevolution.response;

import lombok.*;

import java.io.Serializable;
import java.time.ZonedDateTime;

@Builder
@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrueVueReactivationResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String epc;

    private Boolean success;

    private String statusMessage;

    private String errorMessage;

    private String statusCode;

    private ZonedDateTime reactivatedAt;

    private String traceId;

    private String orderId;
}
