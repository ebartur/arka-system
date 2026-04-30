package pe.com.arka.orders.model.order.exceptions;

import pe.com.arka.orders.model.order.OrderStatus;

public class InvalidOrderTransitionException extends DomainException {

    public InvalidOrderTransitionException(String orderId, OrderStatus currentStatus, OrderStatus targetStatus) {
        super(
                "INVALID_ORDER_TRANSITION",
                ErrorCategory.CONFLICT,
                "La orden " + orderId + " no puede pasar de " + currentStatus + " a " + targetStatus
        );
    }
}
