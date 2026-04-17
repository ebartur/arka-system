package pe.com.arka.orders.model.order.exceptions;

import pe.com.arka.orders.model.order.OrderStatus;

public class InvalidOrderTransitionException extends RuntimeException {

    public InvalidOrderTransitionException(String orderId, OrderStatus currentStatus, OrderStatus targetStatus) {
        super("La orden " + orderId + " no puede pasar de " + currentStatus + " a " + targetStatus);
    }
}