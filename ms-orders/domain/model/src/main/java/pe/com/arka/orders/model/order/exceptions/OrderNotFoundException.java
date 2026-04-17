package pe.com.arka.orders.model.order.exceptions;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String orderId) {
        super("La orden " + orderId + " no existe");
    }
}