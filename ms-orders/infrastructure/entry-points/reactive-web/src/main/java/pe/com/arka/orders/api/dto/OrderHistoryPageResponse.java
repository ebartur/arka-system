package pe.com.arka.orders.api.dto;

import pe.com.arka.orders.model.order.OrderHistoryPage;

import java.util.List;

public record OrderHistoryPageResponse(
        int currentPage,
        int pageSize,
        long totalItems,
        int totalPages,
        List<CreateOrderResponse> orders
) {
    public static OrderHistoryPageResponse fromDomain(OrderHistoryPage page) {
        return new OrderHistoryPageResponse(
                page.currentPage(),
                page.pageSize(),
                page.totalItems(),
                page.totalPages(),
                page.orders().stream().map(CreateOrderResponse::fromDomain).toList()
        );
    }
}
