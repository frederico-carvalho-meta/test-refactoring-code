package br.com.lojasrenner.isldevolution.response;

import lombok.*;

import java.io.Serializable;
import java.time.ZonedDateTime;

@Builder
@Getter
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseNoteResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String content;
    private ZonedDateTime createdAt;
    private ZonedDateTime expiresAt;
    private Boolean isRead;
    private String menuName;
    private String appName;
}
