package br.com.lojasrenner.isldevolution.cucumber.stub;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.com.lojasrenner.isldevolution.cucumber.datatable.FindInvoicedOrderOmsResponseDataTable;
import br.com.lojasrenner.isldevolution.exception.FeignExceptionTest;
import br.com.lojasrenner.isldevolution.facade.RetireNaLojaClient;
import br.com.lojasrenner.isldevolution.request.ConfirmDevolutionRetireRequest;
import br.com.lojasrenner.isldevolution.response.ConfirmDevolutionRetireResponse;
import br.com.lojasrenner.isldevolution.response.DevolutionRetireResponse;

public class RetireNaLojaClientStub implements RetireNaLojaClient {

    private static Map<String, DevolutionRetireResponse> findOrdersDevolutionResponse;

    static {
    	findOrdersDevolutionResponse = new HashMap<>();
    }
    
    public static void cadastrarFindOrdersDevolutionResponse(List<FindInvoicedOrderOmsResponseDataTable> dataTable) {
    	DevolutionRetireResponse findInvoicedOrderOmsResponse = DevolutionRetireResponse.builder()
                .build();
        findOrdersDevolutionResponse.put(dataTable.get(0).getStoreCode(), findInvoicedOrderOmsResponse);
    }

	@Override
	public DevolutionRetireResponse getOrdersDevolution(Long storeCode, Integer page, Integer size) {
		DevolutionRetireResponse ordersInformationResponse = findOrdersDevolutionResponse.get(storeCode.toString());
        if (ordersInformationResponse == null) {
            throw new FeignExceptionTest("Não possui FindOrdersDevolutionResponse de teste configurado!");
        }
        return ordersInformationResponse;
	}

	@Override
	public ConfirmDevolutionRetireResponse confirmDevolution(String storeCode, String locale,
			ConfirmDevolutionRetireRequest request, String token) {
		return null;
	}

	@Override
	public DevolutionRetireResponse.OrderDevolutionRetireResponse getOrderByCode(String numeroPedido) {
		return null;
	}
}