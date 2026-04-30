package pe.com.arka.orders.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pe.com.arka.orders.model.order.CreateOrderCommand;
import pe.com.arka.orders.model.order.CreateOrderItemCommand;

import java.util.List;

@Schema(description = "Solicitud para crear una orden")
public record CreateOrderRequest(
        @Schema(example = "cust-int-2")
        String customerId,
        @Schema(example = "tester@arka.com")
        String customerEmail,
        @Schema(example = "INTEGRAL-OK-1776980408")
        String reference,
        @Schema(example = "CARD")
        String paymentMethod,
        @Schema(example = "tok_visa")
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
