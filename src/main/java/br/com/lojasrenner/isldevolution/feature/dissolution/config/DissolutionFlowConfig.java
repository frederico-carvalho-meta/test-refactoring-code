package br.com.lojasrenner.isldevolution.feature.dissolution.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "dissolution.config")
@Data
public class DissolutionFlowConfig  {

    private Integer expiredRetireDays = 10;

    private Boolean expiredRetireEnabled = true;

    private Integer lossesQueueDays = 90;

    private Boolean lossesQueueEnabled = true;

    private Integer vtMaxRetries = 3;

    private Boolean vtGenerationEnabled = true;

    private Boolean rmaGenerationEnabled = true;

    private String expiredOrdersCron = "0 0 0 * * *";

    private Boolean schedulersEnabled = true;

    private Boolean auditingEnabled = true;

    private Boolean detailedLogsEnabled = true;

    private String deliveryFailureCron = "0 0 1 * * *";

    private String lossesOrdersCron = "0 0 2 * * *";

    private Integer vtTimeout = 30000;

    private Integer rmaTimeout = 30000;

    private Boolean autoStockIntegration = true;

    private Integer logRetention = 90;

    private List<String> enabledStores = new ArrayList<>();
}
