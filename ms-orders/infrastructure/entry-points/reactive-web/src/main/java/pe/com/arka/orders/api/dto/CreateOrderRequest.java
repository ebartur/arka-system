package pe.com.arka.orders.api.dto;

import pe.com.arka.orders.model.order.CreateOrderCommand;
import pe.com.arka.orders.model.order.CreateOrderItemCommand;

import java.util.List;

public record CreateOrderRequest(
        String customerId,
        String customerEmail,
        String reference,
        String paymentMethod,
        String paymentToken,
        List<CreateOrderItemRequest> items
) {
    public CreateOrderCommand toCommand(String fallbackEmail) {
        String resolvedEmail = customerEmail != null && !customerEmail.isBlank() ? customerEmail : fallbackEmail;
        List<CreateOrderItemCommand> commandItems = items == null
                ? List.of()
                : items.stream().map(CreateOrderItemRequest::toCommand).toList();
        return new CreateOrderCommand(customerId, resolvedEmail, reference, paymentMethod, paymentToken, commandItems);
    }
}
