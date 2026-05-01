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
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.time.Instant;
import java.time.Duration;
import java.time.ZoneId;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class S3SalesSummaryExportGateway implements SalesSummaryExportGateway {

    private final ObjectMapper objectMapper;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final boolean enabled;
    private final String bucketName;
    private final String viewerBaseUrl;
    private final long presignDurationMinutes;

    public S3SalesSummaryExportGateway(
            ObjectMapper objectMapper,
            @Value("${reports.export.s3.enabled:true}") boolean enabled,
            @Value("${reports.export.s3.bucket:arka-reports-exports}") String bucketName,
            @Value("${reports.export.s3.endpoint:}") String endpoint,
            @Value("${reports.export.s3.region:us-east-1}") String region,
            @Value("${reports.export.s3.access-key:test}") String accessKey,
            @Value("${reports.export.s3.secret-key:test}") String secretKey,
            @Value("${reports.export.s3.path-style-access:true}") boolean pathStyleAccess,
            @Value("${reports.export.s3.viewer-base-url:http://localhost:8094}") String viewerBaseUrl,
            @Value("${reports.export.s3.presign-duration-minutes:30}") long presignDurationMinutes
    ) {
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.bucketName = bucketName;
        this.viewerBaseUrl = viewerBaseUrl;
        this.presignDurationMinutes = presignDurationMinutes;

        var s3ClientBuilder = S3Client.builder()
                .region(Region.of(region))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(pathStyleAccess).build())
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)));

        var s3PresignerBuilder = S3Presigner.builder()
                .region(Region.of(region))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(pathStyleAccess).build())
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)));

        if (endpoint != null && !endpoint.isBlank()) {
            URI endpointUri = URI.create(endpoint);
            s3ClientBuilder = s3ClientBuilder.endpointOverride(endpointUri);
            s3PresignerBuilder = s3PresignerBuilder.endpointOverride(endpointUri);
        }

        this.s3Client = s3ClientBuilder.build();
        this.s3Presigner = s3PresignerBuilder.build();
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
                    String downloadUrl = buildPresignedGetUrl(objectKey);

                    return new SalesSummaryExportResult(
                            bucketName,
                            objectKey,
                            "s3://" + bucketName + "/" + objectKey,
                            downloadUrl,
                            buildViewerUrl(bucketName, objectKey),
                            exportedAt
                    );
                })
                .onErrorMap(exception -> new InvalidReportException("No fue posible exportar el resumen a S3: " + exception.getMessage()))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<String> loadContent(String bucketName, String objectKey) {
        return Mono.fromCallable(() -> {
                    GetObjectRequest request = GetObjectRequest.builder()
                            .bucket(bucketName)
                            .key(objectKey)
                            .build();

                    ResponseBytes<GetObjectResponse> responseBytes = s3Client.getObjectAsBytes(request);
                    return responseBytes.asUtf8String();
                })
                .onErrorMap(exception -> new InvalidReportException("No fue posible leer el reporte exportado desde S3: " + exception.getMessage()))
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

    private String buildPresignedGetUrl(String objectKey) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(presignDurationMinutes))
                .getObjectRequest(getObjectRequest)
                .build();

        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }

    private String buildViewerUrl(String bucketName, String objectKey) {
        String normalizedBaseUrl = viewerBaseUrl.endsWith("/")
                ? viewerBaseUrl.substring(0, viewerBaseUrl.length() - 1)
                : viewerBaseUrl;

        return normalizedBaseUrl
                + "/report-viewer.html?bucket="
                + URLEncoder.encode(bucketName, StandardCharsets.UTF_8)
                + "&key="
                + URLEncoder.encode(objectKey, StandardCharsets.UTF_8);
    }
}
