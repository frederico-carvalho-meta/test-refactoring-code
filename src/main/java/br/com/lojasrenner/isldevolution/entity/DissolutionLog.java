package br.com.lojasrenner.isldevolution.entity;

import lombok.*;
import javax.persistence.*;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "orderCode", "newStatus"})
@Builder
@Table(name = "DISSOLUTION_LOG")
public class DissolutionLog implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String SEQUENCE_NAME = "DISSOLUTION_LOG_SEQ";

    @Id
    @GeneratedValue(generator = SEQUENCE_NAME, strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ORDER_ID")
    private Long orderId;

    @Column(name = "ORDER_CODE")
    private String orderCode;

    @Column(name = "ACTION_TYPE")
    private String actionType;

    @Column(name = "PREVIOUS_STATUS")
    private String previousStatus;

    @Column(name = "NEW_STATUS")
    private String newStatus;

    @Column(name = "DETAILS", length = 2000)
    private String details;

    @Column(name = "COLLABORATOR_MATRICULA")
    private String collaboratorMatricula;

    @Column(name = "EXECUTED_AT")
    private ZonedDateTime executedAt;

    @Column(name = "EXECUTION_RESULT")
    private String executionResult;

    @Column(name = "ATTEMPT_NUMBER")
    private Integer attemptNumber;

    @Column(name = "MAX_RETRIES")
    private Integer maxRetries;

    @Column(name = "FAILURE_REASON", length = 2000)
    private String failureReason;

    @Column(name = "TRACE_ID")
    private String traceId;

}