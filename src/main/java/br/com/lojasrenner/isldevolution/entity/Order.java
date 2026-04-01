package br.com.lojasrenner.isldevolution.entity;

import static java.lang.Boolean.FALSE;
import static java.util.Objects.isNull;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.PrePersist;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Version;

import br.com.lojasrenner.isldevolution.converter.DeliveryTypeConverter;
import br.com.lojasrenner.isldevolution.converter.OrderStatusConverter;
import br.com.lojasrenner.isldevolution.converter.OrderTypeConverter;
import br.com.lojasrenner.isldevolution.enumerate.DeliveryType;
import br.com.lojasrenner.isldevolution.enumerate.OrderStatus;
import br.com.lojasrenner.isldevolution.enumerate.OrderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "code", "status"})
@Builder
@Table(name = "ORDERR")
public class Order {

    private static final String SEQUENCE_NAME = "ORDER_SEQ";

    @Id
    @GeneratedValue(generator = SEQUENCE_NAME, strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(name = SEQUENCE_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    @Column(name = "ID")
    private Long id;

    @Column(name = "CODE")
    private String code;

    @Column(name = "PARTIAL_ID")
    private String partialId;

    @Column(name = "NUMBERR")
    private String number;

    @Column(name = "WAVE_CODE")
    private String waveCode;

    @Convert(converter = OrderStatusConverter.class)
    @Column(name = "STATUS")
    private OrderStatus status;

    @Column(name = "CREATED")
    private ZonedDateTime created;

    @Column(name = "RECEIVED")
    private ZonedDateTime received;

    @Column(name = "DELIVERED")
    private ZonedDateTime delivered;

    @Column(name = "EXPIRATION_DATE")
    private LocalDate expirationDate;

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ORDER_ID")
    private List<Item> items;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CREATOR_ID", foreignKey = @ForeignKey(name = "ORDER_CREATOR_FK"))
    private Collaborator creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "RESPONSIBLE_ID", foreignKey = @ForeignKey(name = "ORDER_RESPONSIBLE_FK"))
    private Collaborator responsible;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CUSTOMER_ID", foreignKey = @ForeignKey(name = "ORDER_CUSTOMER_FK"))
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ORIGIN_STORE_ID", foreignKey = @ForeignKey(name = "ORDER_STORE_ORIGIN_FK"))
    private Store originStore;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TARGET_STORE_ID", foreignKey = @ForeignKey(name = "ORDER_STORE_TARGET_FK"))
    private Store targetStore;

    @Convert(converter = OrderTypeConverter.class)
    @Column(name = "TYPEE")
    private OrderType type;

    @Column(name = "TAG")
    private String tag;

    @Column(name = "PRIORITY")
    private Long priority;

    @Column(name = "GROUP_PRIORITY")
    private Long groupPriority;

    @Column(name = "ALLOW_PARTIAL_BILLING")
    private Boolean allowPartialBilling;

    @Convert(converter = DeliveryTypeConverter.class)
    @Column(name = "DELIVERY_TYPE")
    private DeliveryType deliveryType;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "SHIPPING_ID", foreignKey = @ForeignKey(name = "ORDER_SHIPPING_FK"))
    private Shipping shipping;

    @Column(name = "INVOICE_NUMBER")
    private String invoiceNumber;

    @Column(name = "INVOICE_DATE")
    private ZonedDateTime invoiceDate;

    @Column(name = "NSU")
    private Long nsu;

    @Column(name = "NFE_EXCEPTION_FLOW")
    private Boolean nfeExceptionFlow;

    @Column(name = "INVOICE_PROCESSED")
    private ZonedDateTime invoiceProcessed;

    @Column(name = "STORE_CREDIT_CODE")
    private String storeCreditCode;

    @Column(name = "STORE_CODE_GENERATED")
    private ZonedDateTime storeCodeGenerated;

    @Column(name = "RMA_CODE")
    private String rmaCode;

    @Column(name = "RMA_STATUS")
    private String rmaStatus;

    @Column(name = "RMA_CODE_GENERATED")
    private ZonedDateTime rmaCodeGenerated;

    @Column(name = "DISSOLUTION_DATE")
    private ZonedDateTime dissolutionDate;

    @Column(name = "DISSOLUTION_STATUS")
    private  String dissolutionStatus;

    @Column(name = "DISSOLUTION_REASON_TYPE")
    private String dissolutionReasonType;

    @Column(name = "LOGISTICS_STATUS")
    private String logisticsStatus;

    @Column(name = "LAST_LOGISTICS_UPDATE")
    private ZonedDateTime lastLogisticsUpdate;

    @Column(name = "UPDATED_AT")
    private ZonedDateTime updatedAt;

    @Version
    private long version;

    public void addItem(Item item) {

        if (isNull(this.getItems())) {
            this.setItems(new ArrayList<>());
        }

        this.getItems().add(item);
    }

    public void deliveredTotal() {
        this.setDelivered(ZonedDateTime.now());
        this.setStatus(OrderStatus.TAKEN_TOTAL);
    }

    public void deliveredPartial() {
        this.setDelivered(ZonedDateTime.now());
        this.setStatus(OrderStatus.TAKEN_PARTIAL);
    }

    @PrePersist
    protected void onCreate() {
        setReceived(ZonedDateTime.now());
        setNfeExceptionFlow(FALSE);
    }

    public void expired() {
        setStatus(OrderStatus.EXPIRED);
    }
}