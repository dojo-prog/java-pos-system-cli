package com.doj0.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.doj0.domain.enums.DiscountType;
import com.doj0.domain.model.Discount;
import com.doj0.dto.discount.CreateDiscountDto;
import com.doj0.dto.discount.UpdateDiscountDto;
import com.doj0.exception.DuplicateDiscountException;
import com.doj0.repository.DiscountRepository;
import com.doj0.validation.DiscountValidator;

@ExtendWith(MockitoExtension.class)
class DiscountServiceTest {

    @Mock
    private DiscountRepository discountRepository;

    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        discountService = new DiscountService(
            discountRepository,
            new DiscountValidator()
        );
    }

    @Test
    void createDiscount_duplicateName_throwsAndNeverSaves() {
        CreateDiscountDto dto = new CreateDiscountDto(
            "Summer Sale",
            DiscountType.PERCENTAGE,
            new BigDecimal("10"),
            new BigDecimal("50"),
            true
        );

        when(discountRepository.existsByName("Summer Sale"))
            .thenReturn(true);

        assertThrows(
            DuplicateDiscountException.class,
            () -> discountService.createDiscount(dto)
        );

        verify(discountRepository, never()).save(any(Discount.class));
    }

    @Test
    void createDiscount_validDto_savesWithGeneratedId() {
        CreateDiscountDto dto = new CreateDiscountDto(
            "Summer Sale",
            DiscountType.PERCENTAGE,
            new BigDecimal("10"),
            new BigDecimal("50"),
            true
        );

        when(discountRepository.existsByName("Summer Sale"))
            .thenReturn(false);
        when(discountRepository.save(any(Discount.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Discount result = discountService.createDiscount(dto);

        assertNotNull(result.getId());
        assertEquals("Summer Sale", result.getName());
        assertEquals(DiscountType.PERCENTAGE, result.getType());
        assertEquals(0, result.getValue().compareTo(
            new BigDecimal("10")
        ));
        verify(discountRepository).save(result);
    }

    @Test
    void updateDiscount_partialDto_appliesOnlyProvidedFields() {
        UUID id = UUID.randomUUID();
        Discount discount = new Discount(
            id,
            "Summer Sale",
            DiscountType.PERCENTAGE,
            new BigDecimal("10"),
            new BigDecimal("50"),
            true
        );
        UpdateDiscountDto dto = new UpdateDiscountDto(
            null,
            DiscountType.FIXED_AMOUNT,
            new BigDecimal("25"),
            null,
            false
        );

        when(discountRepository.findById(id))
            .thenReturn(Optional.of(discount));
        when(discountRepository.save(discount))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Discount result = discountService.updateDiscount(id, dto);

        assertEquals("Summer Sale", result.getName());
        assertEquals(DiscountType.FIXED_AMOUNT, result.getType());
        assertEquals(0, result.getValue().compareTo(
            new BigDecimal("25")
        ));
        assertEquals(0, result.getMinimumPurchase().compareTo(
            new BigDecimal("50")
        ));
        assertFalse(result.isActive());
        verify(discountRepository).save(discount);
    }
}
