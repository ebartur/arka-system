package pe.com.arka.cart.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.com.arka.cart.api.dto.AddCartItemRequest;
import pe.com.arka.cart.api.dto.CartAbandonmentCheckResponse;
import pe.com.arka.cart.api.dto.CartResponse;
import pe.com.arka.cart.model.cart.RemoveItemFromCartCommand;
import pe.com.arka.cart.model.cart.exceptions.InvalidCartException;
import pe.com.arka.cart.usecase.cart.AddItemToCartUseCase;
import pe.com.arka.cart.usecase.cart.GetCartByCustomerUseCase;
import pe.com.arka.cart.usecase.cart.MarkAbandonedCartsUseCase;
import pe.com.arka.cart.usecase.cart.RemoveItemFromCartUseCase;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping(value = "/api/v1/cart", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class ApiRest {

    private final AddItemToCartUseCase addItemToCartUseCase;
    private final GetCartByCustomerUseCase getCartByCustomerUseCase;
    private final RemoveItemFromCartUseCase removeItemFromCartUseCase;
    private final MarkAbandonedCartsUseCase markAbandonedCartsUseCase;
    private final long abandonmentMinutes;

    public ApiRest(
            AddItemToCartUseCase addItemToCartUseCase,
            GetCartByCustomerUseCase getCartByCustomerUseCase,
            RemoveItemFromCartUseCase removeItemFromCartUseCase,
            MarkAbandonedCartsUseCase markAbandonedCartsUseCase,
            @org.springframework.beans.factory.annotation.Value("${cart.abandonment-minutes:15}") long abandonmentMinutes
    ) {
        this.addItemToCartUseCase = addItemToCartUseCase;
        this.getCartByCustomerUseCase = getCartByCustomerUseCase;
        this.removeItemFromCartUseCase = removeItemFromCartUseCase;
        this.markAbandonedCartsUseCase = markAbandonedCartsUseCase;
        this.abandonmentMinutes = abandonmentMinutes;
    }

    @PostMapping(path = "/items", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<CartResponse> addItem(@RequestBody Mono<AddCartItemRequest> request) {
        return request
                .switchIfEmpty(Mono.error(new InvalidCartException("El cuerpo de la solicitud es obligatorio")))
                .map(AddCartItemRequest::toCommand)
                .flatMap(addItemToCartUseCase::execute)
                .map(CartResponse::fromDomain);
    }

    @GetMapping(path = "/{customerId}")
    @ResponseStatus(HttpStatus.OK)
    public Mono<CartResponse> getCartByCustomer(@PathVariable("customerId") String customerId) {
        return getCartByCustomerUseCase.execute(customerId)
                .map(CartResponse::fromDomain);
    }

    @DeleteMapping(path = "/{customerId}/items/{productId}")
    @ResponseStatus(HttpStatus.OK)
    public Mono<CartResponse> removeItem(
            @PathVariable("customerId") String customerId,
            @PathVariable("productId") String productId
    ) {
        return removeItemFromCartUseCase.execute(new RemoveItemFromCartCommand(customerId, productId))
                .map(CartResponse::fromDomain);
    }

    @PostMapping(path = "/abandonment/check")
    @ResponseStatus(HttpStatus.OK)
    public Mono<CartAbandonmentCheckResponse> checkAbandonment(
            @RequestParam(name = "minutes", required = false) Long minutes
    ) {
        long effectiveMinutes = minutes == null ? abandonmentMinutes : minutes;
        if (effectiveMinutes < 0) {
            return Mono.error(new InvalidCartException("El parametro minutes debe ser mayor o igual que cero"));
        }

        Instant checkedAt = Instant.now();
        Instant threshold = checkedAt.minus(effectiveMinutes, ChronoUnit.MINUTES);

        return markAbandonedCartsUseCase.execute(threshold, checkedAt)
                .collectList()
                .map(carts -> CartAbandonmentCheckResponse.fromDomain(carts, checkedAt));
    }
}
