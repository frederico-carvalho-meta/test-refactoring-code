package br.com.lojasrenner.isldevolution.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Optional;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import br.com.lojasrenner.isldevolution.entity.Customer;
import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.enumerate.Message;
import br.com.lojasrenner.isldevolution.repository.OrderRepository;
import br.com.lojasrenner.isldevolution.repository.PartOrderRefoundRepository;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrderDetailResponse;

@RunWith(MockitoJUnitRunner.class)
public class FindDevolutionOrderDetailByCodeServiceTest {

    @InjectMocks
    private FindDevolutionOrderDetailByCodeService service;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PartOrderRefoundRepository partOrderRefoundRepository;

    @Mock
    private MessageService messageService;

    private static final String ORDER_CODE = "200000431936-100";
    private static final Long STORE_CODE = 1234L;
    private static final String ERROR_MESSAGE = "Ordem não encontrada para o código: " + ORDER_CODE;
    private static final String UNEXPECTED_ERROR_MESSAGE = "Erro inesperado";

    @Before
    public void setUp() {
        when(messageService.get(eq(Message.ORDER_NOT_FOUND_BY_CODE), any()))
                .thenReturn(ERROR_MESSAGE);
        when(messageService.get(Message.UNEXPECTED_FAILURE))
                .thenReturn(UNEXPECTED_ERROR_MESSAGE);
    }

    @Test
    public void deveRetornarDetalhesDaOrdemQuandoEncontrada() {
        Customer customer = Customer.builder()
                .name("Cliente Teste")
                .identificationDocument("12345678900")
                .email("teste@teste.com")
                .phone("51999999999")
                .build();

        Order order = Order.builder()
                .code(ORDER_CODE)
                .customer(customer)
                .items(new ArrayList<>())
                .build();

        when(orderRepository.findByCodeWithItemsAndStore(ORDER_CODE, STORE_CODE.toString()))
                .thenReturn(Optional.of(order));

        FindDevolutionOrderDetailResponse response = service.execute(ORDER_CODE, STORE_CODE);

        assertNotNull(response);
        assertEquals(ORDER_CODE, response.getCode());
        assertNull(response.getError());
    }

    @Test
    public void deveRetornarErroQuandoOrdemNaoEncontrada() {
        when(orderRepository.findByCodeWithItemsAndStore(ORDER_CODE, STORE_CODE.toString()))
                .thenReturn(Optional.empty());

        FindDevolutionOrderDetailResponse response = service.execute(ORDER_CODE, STORE_CODE);

        assertNotNull(response);
        assertEquals(ORDER_CODE, response.getCode());
        assertEquals(ERROR_MESSAGE, response.getError());
    }

    @Test
    public void deveRetornarErroQuandoOcorreExcecaoInesperada() {
        when(orderRepository.findByCodeWithItemsAndStore(ORDER_CODE, STORE_CODE.toString()))
                .thenThrow(new RuntimeException("Erro inesperado"));

        FindDevolutionOrderDetailResponse response = service.execute(ORDER_CODE, STORE_CODE);

        assertNotNull(response);
        assertEquals(ORDER_CODE, response.getCode());
        assertEquals(UNEXPECTED_ERROR_MESSAGE, response.getError());
    }
}
