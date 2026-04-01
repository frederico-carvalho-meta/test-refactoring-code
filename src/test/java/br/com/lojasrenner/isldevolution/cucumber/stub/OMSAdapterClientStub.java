package br.com.lojasrenner.isldevolution.cucumber.stub;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.com.lojasrenner.isldevolution.cucumber.datatable.FindInvoicedOrderOmsResponseDataTable;
import br.com.lojasrenner.isldevolution.enumerate.OrderType;
import br.com.lojasrenner.isldevolution.exception.FeignExceptionTest;
import br.com.lojasrenner.isldevolution.facade.OMSAdapterClient;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionOrderRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionResponse;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrdersResponse;

public class OMSAdapterClientStub implements OMSAdapterClient {

    private static Map<String, FindDevolutionOrdersResponse> findOrdersDevolutionResponse;

    static {
    	findOrdersDevolutionResponse = new HashMap<>();
    }
    
    public static void cadastrarFindOrdersDevolutionResponse(List<FindInvoicedOrderOmsResponseDataTable> dataTable) {
    	FindDevolutionOrdersResponse findInvoicedOrderOmsResponse = FindDevolutionOrdersResponse.builder()
    			.source(dataTable.get(0).getSource())
    			.code(dataTable.get(0).getCode())
    			.type(OrderType.RESERVE)
                .build();
        findOrdersDevolutionResponse.put(dataTable.get(0).getStoreCode(), findInvoicedOrderOmsResponse);
    }

	@Override
	public List<FindDevolutionOrdersResponse> getDevolutionOrders(String applicationName, String company,
			Long storeCode, String collaboratorUid, String locale, Integer page, Integer size) {
		FindDevolutionOrdersResponse ordersInformationResponse = findOrdersDevolutionResponse.get(storeCode.toString());
        if (ordersInformationResponse == null) {
            throw new FeignExceptionTest("Não possui FindOrdersDevolutionResponse de teste configurado!");
        }
        return Arrays.asList(ordersInformationResponse);
	}

	@Override
	public ConfirmDevolutionResponse confirmDevolution(String applicationName, String company,
			List<ConfirmDevolutionOrderRequest> request) {
		// TODO Auto-generated method stub
		return null;
	}
}