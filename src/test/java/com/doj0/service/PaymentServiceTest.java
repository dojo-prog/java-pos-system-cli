package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doj0.domain.enums.PaymentMethod;
import com.doj0.domain.enums.PaymentStatus;
import com.doj0.domain.model.Payment;
import com.doj0.dto.payment.CreatePaymentDto;
import com.doj0.dto.payment.UpdatePaymentDto;
import com.doj0.repository.PaymentRepository;
import com.doj0.validation.PaymentValidator;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
        Instant.parse("2026-01-01T10:00:00Z"),
        ZoneOffset.UTC
    );
    private static final LocalDateTime NOW =
        LocalDateTime.now(FIXED_CLOCK);

    @Mock
    private PaymentRepository paymentRepository;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(
            paymentRepository,
            new PaymentValidator(),
            FIXED_CLOCK
        );
    }

    @Test
    void createPayment_setsGeneratedIdAndTimestampFromClock() {
        CreatePaymentDto dto = new CreatePaymentDto(
            PaymentMethod.CASH,
            PaymentStatus.PENDING,
            new BigDecimal("60.00"),
            new BigDecimal("50.00"),
            new BigDecimal("10.00")
        );

        when(paymentRepository.save(any(Payment.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.createPayment(dto);

        assertNotNull(result.getId());
        assertEquals(PaymentMethod.CASH, result.getMethod());
        assertEquals(PaymentStatus.PENDING, result.getStatus());
        assertEquals(NOW, result.getPaidAt());
        verify(paymentRepository).save(result);
    }

    @Test
    void updatePayment_validTransition_updatesStatusAndSaves() {
        UUID id = UUID.randomUUID();
        Payment payment = payment(id, PaymentStatus.PENDING);

        when(paymentRepository.findById(id))
            .thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.updatePayment(
            id,
            new UpdatePaymentDto(null, PaymentStatus.COMPLETED)
        );

        assertEquals(PaymentStatus.COMPLETED, result.getStatus());
        verify(paymentRepository).save(payment);
    }

    @Test
    void updatePayment_invalidTransition_throwsAndNeverSaves() {
        UUID id = UUID.randomUUID();
        Payment payment = payment(id, PaymentStatus.COMPLETED);

        when(paymentRepository.findById(id))
            .thenReturn(Optional.of(payment));

        assertThrows(
            IllegalArgumentException.class,
            () -> paymentService.updatePayment(
                id,
                new UpdatePaymentDto(null, PaymentStatus.PENDING)
            )
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    private Payment payment(UUID id, PaymentStatus status) {
        return new Payment(
            id,
            PaymentMethod.CASH,
            status,
            null,
            new BigDecimal("50.00"),
            null,
            null
        );
    }
}
