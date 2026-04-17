package pe.com.arka.cart.mongo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import pe.com.arka.cart.model.cart.AddItemToCartCommand;
import pe.com.arka.cart.model.cart.Cart;
import pe.com.arka.cart.model.cart.CartItem;
import pe.com.arka.cart.model.cart.CartStatus;
import pe.com.arka.cart.model.cart.RemoveItemFromCartCommand;
import pe.com.arka.cart.model.cart.exceptions.CartNotFoundException;
import pe.com.arka.cart.model.cart.exceptions.InvalidCartException;
import pe.com.arka.cart.model.cart.gateways.CartRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CartMongoRepositoryAdapter implements CartRepository {

    private final CartMongoRepository repository;
    private final long abandonmentMinutes;

    public CartMongoRepositoryAdapter(
            CartMongoRepository repository,
            @Value("${cart.abandonment-minutes:15}") long abandonmentMinutes
    ) {
        this.repository = repository;
        this.abandonmentMinutes = abandonmentMinutes;
    }

    @Override
    public Mono<Cart> addItem(AddItemToCartCommand command) {
        Instant now = Instant.now();

        return repository.findByCustomerIdAndStatus(command.customerId(), CartStatus.ACTIVE)
                .switchIfEmpty(Mono.just(newCartDocument(command, now)))
                .map(cart -> applyItem(cart, command, now))
                .flatMap(repository::save)
                .map(this::toDomain);
    }

    @Override
    public Mono<Cart> findActiveCartByCustomerId(String customerId) {
        return repository.findByCustomerIdAndStatus(customerId, CartStatus.ACTIVE)
                .map(this::toDomain);
    }

    @Override
    public Mono<Cart> removeItem(RemoveItemFromCartCommand command) {
        return repository.findByCustomerIdAndStatus(command.customerId(), CartStatus.ACTIVE)
                .switchIfEmpty(Mono.error(new CartNotFoundException(
                        "No se encontro un carrito activo para customerId=" + command.customerId()
                )))
                .map(cart -> removeItem(cart, command.productId()))
                .flatMap(repository::save)
                .map(this::toDomain);
    }

    @Override
    public Flux<Cart> findActiveCartsLastUpdatedBefore(Instant threshold) {
        return repository.findAllByStatusAndUpdatedAtBefore(CartStatus.ACTIVE, threshold)
                .filter(this::hasItems)
                .map(this::toDomain);
    }

    @Override
    public Mono<Cart> markCartAsAbandoned(String cartId, Instant abandonedAt) {
        return repository.findByIdAndStatus(cartId, CartStatus.ACTIVE)
                .filter(this::hasItems)
                .map(cart -> markAsAbandoned(cart, abandonedAt))
                .flatMap(repository::save)
                .map(this::toDomain);
    }

    private CartDocument newCartDocument(AddItemToCartCommand command, Instant now) {
        CartDocument cart = new CartDocument();
        cart.setCustomerId(command.customerId());
        cart.setCustomerEmail(command.customerEmail());
        cart.setStatus(CartStatus.ACTIVE);
        cart.setItems(new ArrayList<>());
        cart.setTotalAmount(BigDecimal.ZERO);
        cart.setCreatedAt(now);
        cart.setUpdatedAt(now);
        cart.setExpiresAt(now.plus(abandonmentMinutes, ChronoUnit.MINUTES));
        return cart;
    }

    private CartDocument applyItem(CartDocument cart, AddItemToCartCommand command, Instant now) {
        List<CartItemDocument> items = new ArrayList<>(safeItems(cart));
        int itemIndex = indexOfProduct(items, command.productId());

        if (itemIndex >= 0) {
            CartItemDocument existingItem = items.get(itemIndex);
            int updatedQuantity = existingItem.getQuantity() + command.quantity();
            items.set(itemIndex, buildItem(
                    command.productId(),
                    command.sku(),
                    command.productName(),
                    updatedQuantity,
                    command.unitPrice()
            ));
        } else {
            items.add(buildItem(
                    command.productId(),
                    command.sku(),
                    command.productName(),
                    command.quantity(),
                    command.unitPrice()
            ));
        }

        cart.setCustomerEmail(command.customerEmail());
        cart.setStatus(CartStatus.ACTIVE);
        cart.setItems(items);
        cart.setTotalAmount(calculateTotal(items));
        cart.setUpdatedAt(now);
        cart.setExpiresAt(now.plus(abandonmentMinutes, ChronoUnit.MINUTES));
        cart.setAbandonedAt(null);
        if (cart.getCreatedAt() == null) {
            cart.setCreatedAt(now);
        }
        return cart;
    }

    private CartDocument removeItem(CartDocument cart, String productId) {
        List<CartItemDocument> items = new ArrayList<>(safeItems(cart));
        boolean removed = items.removeIf(item -> productId.equals(item.getProductId()));

        if (!removed) {
            throw new InvalidCartException("El producto " + productId + " no existe en el carrito activo");
        }

        Instant now = Instant.now();
        cart.setItems(items);
        cart.setTotalAmount(calculateTotal(items));
        cart.setUpdatedAt(now);
        cart.setExpiresAt(now.plus(abandonmentMinutes, ChronoUnit.MINUTES));
        cart.setAbandonedAt(null);
        return cart;
    }

    private CartDocument markAsAbandoned(CartDocument cart, Instant abandonedAt) {
        cart.setStatus(CartStatus.ABANDONED);
        cart.setAbandonedAt(abandonedAt);
        cart.setUpdatedAt(abandonedAt);
        return cart;
    }

    private CartItemDocument buildItem(
            String productId,
            String sku,
            String productName,
            int quantity,
            BigDecimal unitPrice
    ) {
        CartItemDocument item = new CartItemDocument();
        item.setProductId(productId);
        item.setSku(sku);
        item.setProductName(productName);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        item.setLineTotal(unitPrice.multiply(BigDecimal.valueOf(quantity)));
        return item;
    }

    private int indexOfProduct(List<CartItemDocument> items, String productId) {
        for (int i = 0; i < items.size(); i++) {
            if (productId.equals(items.get(i).getProductId())) {
                return i;
            }
        }
        return -1;
    }

    private BigDecimal calculateTotal(List<CartItemDocument> items) {
        return items.stream()
                .map(CartItemDocument::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean hasItems(CartDocument cart) {
        return !safeItems(cart).isEmpty();
    }

    private List<CartItemDocument> safeItems(CartDocument cart) {
        return cart.getItems() == null ? List.of() : cart.getItems();
    }

    private Cart toDomain(CartDocument document) {
        return new Cart(
                document.getId(),
                document.getCustomerId(),
                document.getCustomerEmail(),
                document.getStatus(),
                safeItems(document).stream()
                        .map(this::toDomainItem)
                        .toList(),
                document.getTotalAmount(),
                document.getCreatedAt(),
                document.getUpdatedAt(),
                document.getExpiresAt(),
                document.getAbandonedAt()
        );
    }

    private CartItem toDomainItem(CartItemDocument document) {
        return new CartItem(
                document.getProductId(),
                document.getSku(),
                document.getProductName(),
                document.getQuantity(),
                document.getUnitPrice(),
                document.getLineTotal()
        );
    }
}
