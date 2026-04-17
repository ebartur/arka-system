package pe.com.arka.orders.model.order;

import java.util.List;

public record OrderHistoryPage(
        int currentPage,
        int pageSize,
        long totalItems,
        int totalPages,
        List<Order> orders
) {
}
