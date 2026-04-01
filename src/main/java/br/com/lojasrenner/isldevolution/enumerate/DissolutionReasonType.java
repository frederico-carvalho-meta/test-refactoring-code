package br.com.lojasrenner.isldevolution.enumerate;

public enum DissolutionReasonType {

    EXPIRED("Pedido expirado"),
    DELIVERY_FAILURE_RETURN("Falha na entrega - EM DEVOLUÇÃO"),
    DELIVERY_FAILURE_COMMERCIAL("Falha na entrega - DEVOLUÇÃO ACORDO COMERCIAL"),
    MANUAL("Desfazimento manual por operador");

    private String description;

    DissolutionReasonType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
