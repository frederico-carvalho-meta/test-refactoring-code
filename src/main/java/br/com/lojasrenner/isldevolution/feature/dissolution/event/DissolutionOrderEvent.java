package br.com.lojasrenner.isldevolution.feature.dissolution.event;

import br.com.lojasrenner.isldevolution.enumerate.DissolutionReasonType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DissolutionOrderEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    private String orderCode;

    private DissolutionReasonType reason;

    private String previousStatus;

    private String newStatus;

    private String vtCode;

    private Boolean vtGenerationSuccess;

    private String rmaCode;

    private Boolean rmaGenerationSuccess;

    private ZonedDateTime eventDate;

    private Integer expirationDay;

    private String logisticsStatus;
}
