package pe.com.arka.orders.model.order.exceptions;

public class OrderNotFoundException extends DomainException {

    public OrderNotFoundException(String orderId) {
        super("ORDER_NOT_FOUND", ErrorCategory.NOT_FOUND, "La orden " + orderId + " no existe");
    }
}
