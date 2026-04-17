package pe.com.arka.payment.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.com.arka.payment.api.dto.ChargePaymentRequest;
import pe.com.arka.payment.api.dto.PaymentResponse;
import pe.com.arka.payment.api.dto.RefundPaymentRequest;
import pe.com.arka.payment.usecase.payment.ChargePaymentUseCase;
import pe.com.arka.payment.usecase.payment.GetPaymentByReferenceUseCase;
import pe.com.arka.payment.usecase.payment.RefundPaymentUseCase;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/payment", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
public class ApiRest {

    private final ChargePaymentUseCase chargePaymentUseCase;
    private final RefundPaymentUseCase refundPaymentUseCase;
    private final GetPaymentByReferenceUseCase getPaymentByReferenceUseCase;

    public ApiRest(
            ChargePaymentUseCase chargePaymentUseCase,
            RefundPaymentUseCase refundPaymentUseCase,
            GetPaymentByReferenceUseCase getPaymentByReferenceUseCase
    ) {
        this.chargePaymentUseCase = chargePaymentUseCase;
        this.refundPaymentUseCase = refundPaymentUseCase;
        this.getPaymentByReferenceUseCase = getPaymentByReferenceUseCase;
    }

    @PostMapping(path = "/charges", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Mono<PaymentResponse> charge(@RequestBody Mono<ChargePaymentRequest> request) {
        return request
                .map(ChargePaymentRequest::toCommand)
                .flatMap(chargePaymentUseCase::execute)
                .map(PaymentResponse::fromDomain);
    }

    @PostMapping(path = "/refunds", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Mono<PaymentResponse> refund(@RequestBody Mono<RefundPaymentRequest> request) {
        return request
                .map(RefundPaymentRequest::toCommand)
                .flatMap(refundPaymentUseCase::execute)
                .map(PaymentResponse::fromDomain);
    }

    @GetMapping(path = "/reference/{reference}")
    @ResponseStatus(HttpStatus.OK)
    public Mono<PaymentResponse> getByReference(@PathVariable("reference") String reference) {
        return getPaymentByReferenceUseCase.execute(reference)
                .map(PaymentResponse::fromDomain);
    }
}
