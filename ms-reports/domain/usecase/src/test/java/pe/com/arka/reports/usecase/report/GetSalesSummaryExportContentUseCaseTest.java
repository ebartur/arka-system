package pe.com.arka.reports.usecase.report;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.arka.reports.model.report.exceptions.InvalidReportException;
import pe.com.arka.reports.model.report.gateways.SalesSummaryExportGateway;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetSalesSummaryExportContentUseCaseTest {

    @InjectMocks
    private GetSalesSummaryExportContentUseCase useCase;

    @Mock
    private SalesSummaryExportGateway salesSummaryExportGateway;

    @Test
    void shouldTrimParametersAndLoadContent() {
        when(salesSummaryExportGateway.loadContent("bucket", "path/report.json")).thenReturn(Mono.just("{\"ok\":true}"));

        StepVerifier.create(useCase.execute(" bucket ", " path/report.json "))
                .expectNext("{\"ok\":true}")
                .verifyComplete();

        verify(salesSummaryExportGateway).loadContent("bucket", "path/report.json");
    }

    @Test
    void shouldRejectBlankBucket() {
        StepVerifier.create(useCase.execute(" ", "path/report.json"))
                .expectError(InvalidReportException.class)
                .verify();
    }
}
