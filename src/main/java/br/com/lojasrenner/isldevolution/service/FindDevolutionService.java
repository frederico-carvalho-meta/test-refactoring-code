package br.com.lojasrenner.isldevolution.service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import br.com.lojasrenner.isldevolution.response.FindDevolutionOrdersResponse;
import br.com.lojasrenner.isldevolution.validator.FindDevolutionValidator;

@Service
public class FindDevolutionService {

    @Value("${client.applicationName}")
    private String applicationName;

    @Autowired
    private FindDevolutionValidator validator;

    @Autowired
    private FindDevolutionFromRetireService findDevolutionRetireService;
    
    @Autowired
    private FindDevolutionFromOmsService findDevolutionOmsService;

    @Autowired
    private FindDevolutionOrdersDetailsService findDevolutionOrdersDetailsService;

    public List<FindDevolutionOrdersResponse> execute(
    		String collaboratorUid, Long storeCode, String company, String locale, Integer page, Integer size) {

        validator.validate(collaboratorUid, storeCode, company);

        final List<FindDevolutionOrdersResponse> ordersRetire = findDevolutionRetireService.execute(storeCode, page, size);

        List<FindDevolutionOrdersResponse> ordersOms = findDevolutionOmsService
        		.execute(applicationName, company, storeCode, collaboratorUid, locale, page, size);

        ordersRetire.addAll(0, ordersOms);

        Comparator<FindDevolutionOrdersResponse> name =
            Comparator.comparing((FindDevolutionOrdersResponse o) ->
                o.getCustomer().getName(), String::compareToIgnoreCase);

        Comparator<FindDevolutionOrdersResponse> lastName =
            Comparator.comparing((FindDevolutionOrdersResponse o) ->
                o.getCustomer().getLastName(), String::compareToIgnoreCase);

        Comparator<FindDevolutionOrdersResponse> orderCode =
            Comparator.comparing(FindDevolutionOrdersResponse::getCode,
                Comparator.nullsLast(Comparator.naturalOrder()));

        Comparator<FindDevolutionOrdersResponse> sorter = name.thenComparing(lastName).thenComparing(orderCode);

        final List<FindDevolutionOrdersResponse> devolutionOrders = ordersRetire.stream()
                .sorted(sorter)
                .collect(Collectors.toList());

        return findDevolutionOrdersDetailsService.execute(storeCode, company, devolutionOrders);
    }
}