package br.com.lojasrenner.isldevolution.feature.dissolution.config;

import br.com.lojasrenner.isldevolution.entity.Order;
import br.com.lojasrenner.isldevolution.response.FindDevolutionOrdersResponse;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utilitário para garantir ordenação consistente por data de vencimento
 * Todas as listas devem ser ordenadas ASC (do mais antigo para o mais recente)
 */
public class DissolutionOrderSort {

    /**
     * Ordena lista de pedidos por data de vencimento (ASC)
     * Mais antigos primeiro
     */
    public static <T> List<T> sortByExpirationDate(List<T> orders) {
        return orders.stream()
                .sorted((o1, o2) -> {
                    // Extrai data de vencimento do objeto
                    Object date1 = getExpirationDate(o1);
                    Object date2 = getExpirationDate(o2);

                    if (date1 == null || date2 == null) {
                        return 0;
                    }

                    return ((Comparable) date1).compareTo(date2);
                })
                .collect(Collectors.toList());
    }

    /**
     * Extrai data de vencimento do objeto
     */
    private static Object getExpirationDate(Object obj) {
        // Usar reflection para buscar campo de data de vencimento
        try {
            if (obj instanceof Order) {
                return ((Order) obj).getExpirationDate();
            } else if (obj instanceof FindDevolutionOrdersResponse) {
                return ((FindDevolutionOrdersResponse) obj).getExpirationDate();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Comparador para uso em Streams
     */
    public static Comparator<Order> orderComparator() {
        return Comparator.comparing(Order::getExpirationDate);
    }
}
