package br.com.lojasrenner.isldevolution.feature.dissolution.event;

import lombok.*;
import org.springframework.context.ApplicationEvent;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.UUID;

@ToString(of = {"eventId", "orderCode", "logisticsStatus", "eventDate"})
@EqualsAndHashCode(of = "eventId", callSuper = false)
@Getter
@Setter
public class LogisticsEvent extends ApplicationEvent implements Serializable {

    private static final long serialVersionUID = 1L;


    private String eventId;

    private String orderCode;

    private Long orderId;

    private String companyId;

    private Long storeCode;

    private String previousLogisticsStatus;

    private String logisticsStatus;

    private String statusDescription;

    private String trackingCode;

    private String trackingUrl;

    private String carrier;

    private String deliveryService;

    private String lastLocation;

    private String currentCity;

    private String currentState;

    private String currentPostalCode;

    private String gpsCoordinates;

    private ZonedDateTime eventDate;

    private ZonedDateTime expectedDeliveryDate;

    private ZonedDateTime estimatedDeliveryDate;

    private ZonedDateTime actualDeliveryDate;

    private ZonedDateTime receivedAt;

    private String reason;

    private String observations;

    private String errorCode;

    private String errorMessage;

    private Integer deliveryAttempts;

    private Integer maxDeliveryAttempts;

    private ZonedDateTime nextAttemptDate;

    private String recipientName;

    private String recipientPhone;

    private Boolean signatureAvailable;

    private String deliveryPhotoUrl;

    private String correlationId;

    private String source;

    private String schemaVersion;

    private String rawData;

    private Boolean requiresDissolution;

    private Boolean processed;

    private Boolean critical;

    public LogisticsEvent(Object source) {
        super(source);
        initializeDefaults();
    }

    public LogisticsEvent(Object source, String orderCode) {
        super(source);
        this.orderCode = orderCode;
        initializeDefaults();
    }

    public LogisticsEvent(Object source, String eventId, String orderCode, String logisticsStatus) {
        super(source);
        this.eventId = eventId;
        this.orderCode = orderCode;
        this.logisticsStatus = logisticsStatus;
        initializeDefaults();
    }

    private void initializeDefaults() {
        if (this.eventId == null) {
            this.eventId = UUID.randomUUID().toString();
        }
        if (this.eventDate == null) {
            this.eventDate = ZonedDateTime.now();
        }
        if (this.receivedAt == null) {
            this.receivedAt = ZonedDateTime.now();
        }
        if (this.processed == null) {
            this.processed = false;
        }
        if (this.requiresDissolution == null) {
            this.requiresDissolution = false;
        }
        if (this.critical == null) {
            this.critical = false;
        }
    }

    public static LogisticsEventBuilder builder() {
        return new LogisticsEventBuilder();
    }

    public static class LogisticsEventBuilder {
        private Object source = new Object();
        private String eventId;
        private String orderCode;
        private Long orderId;
        private String companyId;
        private Long storeCode;
        private String previousLogisticsStatus;
        private String logisticsStatus;
        private String statusDescription;
        private String trackingCode;
        private String trackingUrl;
        private String carrier;
        private String deliveryService;
        private String lastLocation;
        private String currentCity;
        private String currentState;
        private String currentPostalCode;
        private String gpsCoordinates;
        private ZonedDateTime eventDate;
        private ZonedDateTime expectedDeliveryDate;
        private ZonedDateTime estimatedDeliveryDate;
        private ZonedDateTime actualDeliveryDate;
        private ZonedDateTime receivedAt;
        private String reason;
        private String observations;
        private String errorCode;
        private String errorMessage;
        private Integer deliveryAttempts;
        private Integer maxDeliveryAttempts;
        private ZonedDateTime nextAttemptDate;
        private String recipientName;
        private String recipientPhone;
        private Boolean signatureAvailable;
        private String deliveryPhotoUrl;
        private String correlationId;
        private String sourceField;
        private String schemaVersion;
        private String rawData;
        private Boolean requiresDissolution;
        private Boolean processed;
        private Boolean critical;

        public LogisticsEventBuilder eventId(String eventId) {
            this.eventId = eventId;
            return this;
        }

        public LogisticsEventBuilder orderCode(String orderCode) {
            this.orderCode = orderCode;
            return this;
        }

        public LogisticsEventBuilder orderId(Long orderId) {
            this.orderId = orderId;
            return this;
        }

        public LogisticsEventBuilder companyId(String companyId) {
            this.companyId = companyId;
            return this;
        }

        public LogisticsEventBuilder storeCode(Long storeCode) {
            this.storeCode = storeCode;
            return this;
        }

        public LogisticsEventBuilder previousLogisticsStatus(String previousLogisticsStatus) {
            this.previousLogisticsStatus = previousLogisticsStatus;
            return this;
        }

        public LogisticsEventBuilder logisticsStatus(String logisticsStatus) {
            this.logisticsStatus = logisticsStatus;
            return this;
        }

        public LogisticsEventBuilder statusDescription(String statusDescription) {
            this.statusDescription = statusDescription;
            return this;
        }

        public LogisticsEventBuilder trackingCode(String trackingCode) {
            this.trackingCode = trackingCode;
            return this;
        }

        public LogisticsEventBuilder trackingUrl(String trackingUrl) {
            this.trackingUrl = trackingUrl;
            return this;
        }

        public LogisticsEventBuilder carrier(String carrier) {
            this.carrier = carrier;
            return this;
        }

        public LogisticsEventBuilder deliveryService(String deliveryService) {
            this.deliveryService = deliveryService;
            return this;
        }

        public LogisticsEventBuilder lastLocation(String lastLocation) {
            this.lastLocation = lastLocation;
            return this;
        }

        public LogisticsEventBuilder currentCity(String currentCity) {
            this.currentCity = currentCity;
            return this;
        }

        public LogisticsEventBuilder currentState(String currentState) {
            this.currentState = currentState;
            return this;
        }

        public LogisticsEventBuilder currentPostalCode(String currentPostalCode) {
            this.currentPostalCode = currentPostalCode;
            return this;
        }

        public LogisticsEventBuilder gpsCoordinates(String gpsCoordinates) {
            this.gpsCoordinates = gpsCoordinates;
            return this;
        }

        public LogisticsEventBuilder eventDate(ZonedDateTime eventDate) {
            this.eventDate = eventDate;
            return this;
        }

        public LogisticsEventBuilder expectedDeliveryDate(ZonedDateTime expectedDeliveryDate) {
            this.expectedDeliveryDate = expectedDeliveryDate;
            return this;
        }

        public LogisticsEventBuilder estimatedDeliveryDate(ZonedDateTime estimatedDeliveryDate) {
            this.estimatedDeliveryDate = estimatedDeliveryDate;
            return this;
        }

        public LogisticsEventBuilder actualDeliveryDate(ZonedDateTime actualDeliveryDate) {
            this.actualDeliveryDate = actualDeliveryDate;
            return this;
        }

        public LogisticsEventBuilder receivedAt(ZonedDateTime receivedAt) {
            this.receivedAt = receivedAt;
            return this;
        }

        public LogisticsEventBuilder reason(String reason) {
            this.reason = reason;
            return this;
        }

        public LogisticsEventBuilder observations(String observations) {
            this.observations = observations;
            return this;
        }

        public LogisticsEventBuilder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        public LogisticsEventBuilder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public LogisticsEventBuilder deliveryAttempts(Integer deliveryAttempts) {
            this.deliveryAttempts = deliveryAttempts;
            return this;
        }

        public LogisticsEventBuilder maxDeliveryAttempts(Integer maxDeliveryAttempts) {
            this.maxDeliveryAttempts = maxDeliveryAttempts;
            return this;
        }

        public LogisticsEventBuilder nextAttemptDate(ZonedDateTime nextAttemptDate) {
            this.nextAttemptDate = nextAttemptDate;
            return this;
        }

        public LogisticsEventBuilder recipientName(String recipientName) {
            this.recipientName = recipientName;
            return this;
        }

        public LogisticsEventBuilder recipientPhone(String recipientPhone) {
            this.recipientPhone = recipientPhone;
            return this;
        }

        public LogisticsEventBuilder signatureAvailable(Boolean signatureAvailable) {
            this.signatureAvailable = signatureAvailable;
            return this;
        }

        public LogisticsEventBuilder deliveryPhotoUrl(String deliveryPhotoUrl) {
            this.deliveryPhotoUrl = deliveryPhotoUrl;
            return this;
        }

        public LogisticsEventBuilder correlationId(String correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public LogisticsEventBuilder source(String sourceField) {
            this.sourceField = sourceField;
            return this;
        }

        public LogisticsEventBuilder schemaVersion(String schemaVersion) {
            this.schemaVersion = schemaVersion;
            return this;
        }

        public LogisticsEventBuilder rawData(String rawData) {
            this.rawData = rawData;
            return this;
        }

        public LogisticsEventBuilder requiresDissolution(Boolean requiresDissolution) {
            this.requiresDissolution = requiresDissolution;
            return this;
        }

        public LogisticsEventBuilder processed(Boolean processed) {
            this.processed = processed;
            return this;
        }

        public LogisticsEventBuilder critical(Boolean critical) {
            this.critical = critical;
            return this;
        }

        /**
         * Constrói a instância de LogisticsEvent
         * CORRIGIDO: Retorna objeto totalmente inicializado
         */
        public LogisticsEvent build() {
            LogisticsEvent event = new LogisticsEvent(this.source);

            // Atribuir valores do builder
            if (this.eventId != null) {
                event.eventId = this.eventId;
            }
            event.orderCode = this.orderCode;
            event.orderId = this.orderId;
            event.companyId = this.companyId;
            event.storeCode = this.storeCode;
            event.previousLogisticsStatus = this.previousLogisticsStatus;
            event.logisticsStatus = this.logisticsStatus;
            event.statusDescription = this.statusDescription;
            event.trackingCode = this.trackingCode;
            event.trackingUrl = this.trackingUrl;
            event.carrier = this.carrier;
            event.deliveryService = this.deliveryService;
            event.lastLocation = this.lastLocation;
            event.currentCity = this.currentCity;
            event.currentState = this.currentState;
            event.currentPostalCode = this.currentPostalCode;
            event.gpsCoordinates = this.gpsCoordinates;

            if (this.eventDate != null) {
                event.eventDate = this.eventDate;
            }
            event.expectedDeliveryDate = this.expectedDeliveryDate;
            event.estimatedDeliveryDate = this.estimatedDeliveryDate;
            event.actualDeliveryDate = this.actualDeliveryDate;

            if (this.receivedAt != null) {
                event.receivedAt = this.receivedAt;
            }
            event.reason = this.reason;
            event.observations = this.observations;
            event.errorCode = this.errorCode;
            event.errorMessage = this.errorMessage;
            event.deliveryAttempts = this.deliveryAttempts;
            event.maxDeliveryAttempts = this.maxDeliveryAttempts;
            event.nextAttemptDate = this.nextAttemptDate;
            event.recipientName = this.recipientName;
            event.recipientPhone = this.recipientPhone;
            event.signatureAvailable = this.signatureAvailable;
            event.deliveryPhotoUrl = this.deliveryPhotoUrl;
            event.correlationId = this.correlationId;
            event.source = this.sourceField;
            event.schemaVersion = this.schemaVersion;
            event.rawData = this.rawData;

            if (this.requiresDissolution != null) {
                event.requiresDissolution = this.requiresDissolution;
            }
            if (this.processed != null) {
                event.processed = this.processed;
            }
            if (this.critical != null) {
                event.critical = this.critical;
            }

            return event;
        }
    }
}