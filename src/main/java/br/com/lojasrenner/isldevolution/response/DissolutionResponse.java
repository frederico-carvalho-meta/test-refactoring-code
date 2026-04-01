package br.com.lojasrenner.isldevolution.response;

import lombok.Builder;
import lombok.Data;

import java.time.ZonedDateTime;

@Data
@Builder
public class DissolutionResponse {
    private Boolean success;
    private String message;
    private ZonedDateTime timestamp;
}
