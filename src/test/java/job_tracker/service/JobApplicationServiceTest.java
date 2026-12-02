package job_tracker.service;

import job_tracker.model.JobApplication;
import job_tracker.repository.JobApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository repository;

    @InjectMocks
    private JobApplicationService service;

    private JobApplication sample() {
        JobApplication app = new JobApplication();
        app.setId(1L);
        app.setCompanyName("Infosys");
        app.setJobTitle("Java Developer");
        app.setStatus("APPLIED");
        app.setAppliedDate(LocalDate.of(2026, 11, 23));
        return app;
    }

    @Test
    void create_savesAndReturnsApplication() {
        JobApplication app = sample();
        when(repository.save(app)).thenReturn(app);

        JobApplication result = service.create(app);

        assertEquals("Infosys", result.getCompanyName());
    }

    @Test
    void getById_returnsApplicationWhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample()));

        assertEquals("Java Developer", service.getById(1L).getJobTitle());
    }

    @Test
    void getById_throwsNotFoundWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> service.getById(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void getAll_withStatus_filtersByStatus() {
        when(repository.findByStatus("INTERVIEW")).thenReturn(List.of(sample()));

        assertEquals(1, service.getAll("interview").size());
    }

    @Test
    void delete_removesExistingApplication() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample()));

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void getStats_countsEachStatus() {
        when(repository.countByStatus(anyString())).thenReturn(2L);

        Map<String, Long> stats = service.getStats();

        assertEquals(4, stats.size());
        assertEquals(2L, stats.get("OFFER"));
    }
}