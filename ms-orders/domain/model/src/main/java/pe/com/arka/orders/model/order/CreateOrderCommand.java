package pe.com.arka.orders.model.order;

import java.util.List;

public record CreateOrderCommand(
        String customerId,
        String customerEmail,
        String reference,
        String paymentMethod,
        String paymentToken,
        List<CreateOrderItemCommand> items
) {
    public CreateOrderCommand {
        items = items == null ? List.of() : List.copyOf(items);
    }
}
