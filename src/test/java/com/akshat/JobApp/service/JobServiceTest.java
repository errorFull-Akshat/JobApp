package com.akshat.JobApp.service;

import com.akshat.JobApp.aop.ValidationAspect;
import com.akshat.JobApp.model.JobPost;
import com.akshat.JobApp.repo.JobRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepo repo;

    @InjectMocks
    private JobService service;

    private final JobPost javaJob =
            new JobPost(3, "Java Developer", "Spring Boot APIs", 1, List.of("Java", "Spring Boot"));

    @Test
    void getJobReturnsTheStoredJob() {
        when(repo.findById(3)).thenReturn(Optional.of(javaJob));

        assertThat(service.getJob(3)).isEqualTo(javaJob);
    }

    @Test
    void searchLooksInBothTitleAndDescription() {
        when(repo.findByPostProfileContainingIgnoreCaseOrPostDescContainingIgnoreCase("spring", "spring"))
                .thenReturn(List.of(javaJob));

        assertThat(service.search("spring")).containsExactly(javaJob);
    }

    @Test
    void deleteJobRemovesOnlyThatId() {
        service.deleteJob(3);

        verify(repo).deleteById(3);
    }

    @Test
    void negativeIdIsCorrectedBeforeTheLookup() {
        when(repo.findById(3)).thenReturn(Optional.of(javaJob));
        AspectJProxyFactory factory = new AspectJProxyFactory(service);
        factory.addAspect(new ValidationAspect());
        JobService proxiedService = factory.getProxy();

        assertThat(proxiedService.getJob(-3)).isEqualTo(javaJob);
        verify(repo).findById(3);
    }
}
