package pe.com.arka.reports.export;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pe.com.arka.reports.model.report.SalesSummary;
import pe.com.arka.reports.model.report.SalesSummaryExportResult;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.model.report.gateways.SalesSummaryExportGateway;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.Instant;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class S3SalesSummaryExportGateway implements SalesSummaryExportGateway {

    private final ObjectMapper objectMapper;
    private final S3Client s3Client;
    private final boolean enabled;
    private final String bucketName;

    public S3SalesSummaryExportGateway(
            ObjectMapper objectMapper,
            @Value("${reports.export.s3.enabled:true}") boolean enabled,
            @Value("${reports.export.s3.bucket:arka-reports-exports}") String bucketName,
            @Value("${reports.export.s3.endpoint:http://localhost:4566}") String endpoint,
            @Value("${reports.export.s3.region:us-east-1}") String region,
            @Value("${reports.export.s3.access-key:test}") String accessKey,
            @Value("${reports.export.s3.secret-key:test}") String secretKey,
            @Value("${reports.export.s3.path-style-access:true}") boolean pathStyleAccess
    ) {
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.bucketName = bucketName;
        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .endpointOverride(URI.create(endpoint))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(pathStyleAccess).build())
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .build();
    }

    @Override
    public Mono<SalesSummaryExportResult> export(SalesSummary summary, ZoneId zoneId) {
        if (!enabled) {
            return Mono.error(new InvalidReportException("La exportacion S3 de reportes esta deshabilitada"));
        }

        return Mono.fromCallable(() -> {
                    Instant exportedAt = Instant.now();
                    String objectKey = buildObjectKey(summary, zoneId);
                    byte[] payload = objectMapper.writeValueAsBytes(buildPayload(summary, zoneId, exportedAt));

                    PutObjectRequest request = PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(objectKey)
                            .contentType("application/json")
                            .build();

                    s3Client.putObject(request, RequestBody.fromBytes(payload));

                    return new SalesSummaryExportResult(
                            bucketName,
                            objectKey,
                            "s3://" + bucketName + "/" + objectKey,
                            exportedAt
                    );
                })
                .onErrorMap(exception -> new InvalidReportException("No fue posible exportar el resumen a S3: " + exception.getMessage()))
                .subscribeOn(Schedulers.boundedElastic());
    }

    private String buildObjectKey(SalesSummary summary, ZoneId zoneId) {
        String zoneSlug = zoneId.getId().replace('/', '-');
        return "sales-summary/%s/%s_to_%s.json".formatted(
                zoneSlug,
                summary.fromDate(),
                summary.toDate()
        );
    }

    private Map<String, Object> buildPayload(SalesSummary summary, ZoneId zoneId, Instant exportedAt) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "sales-summary");
        payload.put("zone", zoneId.getId());
        payload.put("exportedAt", exportedAt);
        payload.put("summary", summary);
        return payload;
    }
}
