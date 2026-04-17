package pe.com.arka.payment.r2dbc.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import pe.com.arka.payment.model.payment.Payment;
import pe.com.arka.payment.model.payment.PaymentStatus;
import pe.com.arka.payment.model.payment.gateways.PaymentGateway;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Repository
@RequiredArgsConstructor
public class PaymentReactiveRepositoryAdapter implements PaymentGateway {

    private final DatabaseClient databaseClient;

    @Override
    public Mono<Payment> save(Payment payment) {
        DatabaseClient.GenericExecuteSpec statement = databaseClient.sql("""
                        INSERT INTO payments (
                            id,
                            reference,
                            customer_email,
                            amount,
                            status,
                            payment_method,
                            payment_token_masked,
                            provider_response,
                            reason,
                            processed_at,
                            refunded_at
                        ) VALUES (
                            :id,
                            :reference,
                            :customerEmail,
                            :amount,
                            :status,
                            :paymentMethod,
                            :paymentTokenMasked,
                            :providerResponse,
                            :reason,
                            :processedAt,
                            :refundedAt
                        )
                        ON CONFLICT (reference) DO UPDATE
                        SET customer_email = EXCLUDED.customer_email,
                            amount = EXCLUDED.amount,
                            status = EXCLUDED.status,
                            payment_method = EXCLUDED.payment_method,
                            payment_token_masked = EXCLUDED.payment_token_masked,
                            provider_response = EXCLUDED.provider_response,
                            reason = EXCLUDED.reason,
                            processed_at = EXCLUDED.processed_at,
                            refunded_at = EXCLUDED.refunded_at
                        """)
                .bind("id", payment.id())
                .bind("reference", payment.reference())
                .bind("customerEmail", payment.customerEmail())
                .bind("amount", normalize(payment.amount()))
                .bind("status", payment.status().name())
                .bind("paymentMethod", payment.paymentMethod())
                .bind("processedAt", payment.processedAt().atOffset(ZoneOffset.UTC));

        statement = bindNullable(statement, "paymentTokenMasked", payment.paymentTokenMasked(), String.class);
        statement = bindNullable(statement, "providerResponse", payment.providerResponse(), String.class);
        statement = bindNullable(statement, "reason", payment.reason(), String.class);
        statement = bindNullable(
                statement,
                "refundedAt",
                payment.refundedAt() == null ? null : payment.refundedAt().atOffset(ZoneOffset.UTC),
                java.time.OffsetDateTime.class
        );

        return statement.fetch()
                .rowsUpdated()
                .then(findByReference(payment.reference()));
    }

    @Override
    public Mono<Payment> findByReference(String reference) {
        return databaseClient.sql("""
                        SELECT id,
                               reference,
                               customer_email,
                               amount,
                               status,
                               payment_method,
                               payment_token_masked,
                               provider_response,
                               reason,
                               processed_at,
                               refunded_at
                        FROM payments
                        WHERE reference = :reference
                        """)
                .bind("reference", reference)
                .map((row, metadata) -> new Payment(
                        row.get("id", String.class),
                        row.get("reference", String.class),
                        row.get("customer_email", String.class),
                        normalize(row.get("amount", BigDecimal.class)),
                        PaymentStatus.valueOf(row.get("status", String.class)),
                        row.get("payment_method", String.class),
                        row.get("payment_token_masked", String.class),
                        row.get("provider_response", String.class),
                        row.get("reason", String.class),
                        toInstant(row.get("processed_at", LocalDateTime.class)),
                        toNullableInstant(row.get("refunded_at", LocalDateTime.class))
                ))
                .one();
    }

    private BigDecimal normalize(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : value.setScale(2, RoundingMode.HALF_UP);
    }

    private Instant toInstant(LocalDateTime value) {
        return value == null ? Instant.now() : value.toInstant(ZoneOffset.UTC);
    }

    private Instant toNullableInstant(LocalDateTime value) {
        return value == null ? null : value.toInstant(ZoneOffset.UTC);
    }

    private <T> DatabaseClient.GenericExecuteSpec bindNullable(
            DatabaseClient.GenericExecuteSpec statement,
            String parameter,
            T value,
            Class<T> type
    ) {
        return value == null ? statement.bindNull(parameter, type) : statement.bind(parameter, value);
    }
}
