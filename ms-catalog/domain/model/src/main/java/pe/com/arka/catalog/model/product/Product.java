package pe.com.arka.catalog.model.product;

import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Getter
@ToString
@EqualsAndHashCode(of = "sku")
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Product {
    private final String id;
    private final String sku;
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final Integer stock;
    private final Instant createdAt;

    public static Product createNew(String id, String sku, String name, String description, BigDecimal price, Integer stock, Instant createdAt) {
        if (sku == null || sku.isBlank()) throw new IllegalArgumentException("SKU no puede estar vacío");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nombre no puede estar vacío");
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Precio no puede ser negativo");
        if (stock == null || stock < 0) throw new IllegalArgumentException("Stock no puede ser negativo");
        Objects.requireNonNull(id, "id es requerido");
        Objects.requireNonNull(createdAt, "createdAt es requerido");
        return Product.builder()
                .id(id)
                .sku(sku.trim())
                .name(name.trim())
                .description(description == null ? "" : description.trim())
                .price(price)
                .stock(stock)
                .createdAt(createdAt)
                .build();
    }
}
