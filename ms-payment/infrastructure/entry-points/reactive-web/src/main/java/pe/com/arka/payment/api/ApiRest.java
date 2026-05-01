package pe.com.arka.payment.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.com.arka.payment.api.dto.ApiErrorResponse;
import pe.com.arka.payment.api.dto.ChargePaymentRequest;
import pe.com.arka.payment.api.dto.PaymentResponse;
import pe.com.arka.payment.api.dto.RefundPaymentRequest;
import pe.com.arka.payment.usecase.payment.ChargePaymentUseCase;
import pe.com.arka.payment.usecase.payment.GetPaymentByReferenceUseCase;
import pe.com.arka.payment.usecase.payment.RefundPaymentUseCase;
import reactor.core.publisher.Mono;

@RestController
@Tag(name = "Payment", description = "Cobros, refunds y consulta por referencia")
@SecurityRequirement(name = "bearerAuth")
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

    @Operation(summary = "Procesar cobro", description = "Procesa un cobro simulado y devuelve el estado del pago.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pago procesado",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Solicitud de pago invalida",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno controlado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(path = "/charges", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Mono<PaymentResponse> charge(@RequestBody Mono<ChargePaymentRequest> request) {
        return request
                .map(ChargePaymentRequest::toCommand)
                .flatMap(chargePaymentUseCase::execute)
                .map(PaymentResponse::fromDomain);
    }

    @Operation(summary = "Procesar refund", description = "Compensa un pago aprobado y mantiene idempotencia si ya fue refundado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Refund procesado",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Refund invalido",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Pago no encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(path = "/refunds", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Mono<PaymentResponse> refund(@RequestBody Mono<RefundPaymentRequest> request) {
        return request
                .map(RefundPaymentRequest::toCommand)
                .flatMap(refundPaymentUseCase::execute)
                .map(PaymentResponse::fromDomain);
    }

    @Operation(summary = "Consultar pago por referencia", description = "Obtiene el estado de un pago usando la referencia de negocio.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pago encontrado",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))),
            @ApiResponse(responseCode = "404", description = "Pago no encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping(path = "/reference/{reference}")
    @ResponseStatus(HttpStatus.OK)
    public Mono<PaymentResponse> getByReference(
            @Parameter(description = "Referencia de negocio", example = "INTEGRAL-OK-1776980408")
            @PathVariable("reference") String reference
    ) {
        return getPaymentByReferenceUseCase.execute(reference)
                .map(PaymentResponse::fromDomain);
    }
}
