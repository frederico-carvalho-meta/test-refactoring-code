package br.com.lojasrenner.isldevolution.entity;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@Builder
@Table(name = "TB_PART_ORDER_REFOUND", schema = "OMS_OWNER")
public class PartOrderRefound {

    @Id
    @Column(name = "ID")
    private String id;

    @Column(name = "EXTERNAL_ID")
    private String externalId;

    @Column(name = "ISSUE_DATE")
    private Timestamp issueDate;

    @Column(name = "QNT_NOT_FOUND")
    private Integer qntNotFound;

    @Column(name = "REMAINING_AMOUNT")
    private Double remainingAmount;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "VOUCHER_AMOUNT")
    private Double voucherAmount;

    @Column(name = "VOUCHER_CODE")
    private String voucherCode;

    @Column(name = "PART_ORDER_ID")
    private String partOrderId;

    @Column(name = "GIVEX_NUMBER")
    private String givexNumber;

    @Column(name = "PAYMENT_ID")
    private String paymentId;

    @Column(name = "REASON")
    private String reason;

    @Column(name = "UPDATED_AT")
    private Timestamp updatedAt;

    @Column(name = "VERSION")
    private Integer version;

    @Column(name = "ORDER_CREATED_DATE")
    private Timestamp orderCreatedDate;

    @Column(name = "REFUND_METHOD")
    private String refundMethod;

    @Column(name = "CHANNEL")
    private String channel;

    @Column(name = "REFUND_EXTERNAL_ID")
    private String refundExternalId;
}

