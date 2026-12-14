package com.hpote.backend.reviews;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hpote.backend.common.ApiExceptionDto;
import com.hpote.backend.notification.service.NotificationService;
import com.hpote.backend.reviews.dto.CreateServiceReviewRequest;
import com.hpote.backend.reviews.repository.ServiceReviewRepository;
import com.hpote.backend.reviews.service.ServiceReviewService;
import com.hpote.backend.service.models.ServiceRequest;
import com.hpote.backend.service.models.ServiceStatus;
import com.hpote.backend.professional.models.Profession;
import com.hpote.backend.service.repository.ServiceRequestRepository;
import com.hpote.backend.service.repository.ServiceResponseRepository;
import com.hpote.backend.user.model.User;
import com.hpote.backend.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ServiceReviewServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private ServiceRequestRepository requestRepository;
    @Mock
    private ServiceResponseRepository responseRepository;
    @Mock
    private ServiceReviewRepository reviewRepository;
    @Mock
    private NotificationService notificationService;

    private ServiceReviewService reviewService;
    private User customer;

    @BeforeEach
    void setUp() {
        reviewService = new ServiceReviewService(
                userRepository,
                requestRepository,
                responseRepository,
                reviewRepository,
                notificationService);
        customer = User.builder().name("Customer").email("customer@example.com").build();
        customer.setId("customer-id");
    }

    @Test
    void aCustomerCannotReviewAnIncompleteService() {
        ServiceRequest request = ServiceRequest.builder()
                .requester(customer)
                .status(ServiceStatus.builder().name("IN_PROGRESS").build())
                .build();
        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(requestRepository.findByIdAndRequesterId("request-id", customer.getId()))
                .thenReturn(Optional.of(request));
        CreateServiceReviewRequest input = new CreateServiceReviewRequest();
        input.setRating(5);

        assertThrows(ApiExceptionDto.class,
                () -> reviewService.create(customer.getEmail(), "request-id", input));
    }

    @Test
    void completedCommerceBookingCanBeReviewedAgainstItsAssignedProvider() {
        Profession profession = Profession.builder().name("Mechanic").build();
        ServiceRequest request = ServiceRequest.builder()
                .requester(customer)
                .profession(profession)
                .status(ServiceStatus.builder().name("COMPLETED").build())
                .build();
        request.setId("request-id");
        User provider = User.builder().name("Provider").email("provider@example.com")
                .role(com.hpote.backend.user.model.UserRole.builder().name("NORMAL").build())
                .build();
        provider.setId("provider-id");
        provider.addRole(com.hpote.backend.user.model.UserRole.builder().name("PROFESSIONAL").build());
        when(userRepository.findByEmail(customer.getEmail())).thenReturn(Optional.of(customer));
        when(requestRepository.findByIdAndRequesterId("request-id", customer.getId()))
                .thenReturn(Optional.of(request));
        when(reviewRepository.findByServiceRequestId("request-id")).thenReturn(Optional.empty());
        when(userRepository.findById(provider.getId())).thenReturn(Optional.of(provider));
        when(reviewRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        when(reviewRepository.summarizeByProfessionalIds(java.util.List.of(provider.getId())))
                .thenReturn(java.util.List.of());
        CreateServiceReviewRequest input = new CreateServiceReviewRequest();
        input.setRating(5);

        var result=reviewService.createForBooking(
                customer.getEmail(),"request-id",provider.getId(),input);

        assertEquals(provider.getId(),result.getProfessionalId());
        verify(notificationService).create(
                eq(provider),eq("NEW_REVIEW"),anyString(),anyString(),eq(request.getId()));
    }
}
