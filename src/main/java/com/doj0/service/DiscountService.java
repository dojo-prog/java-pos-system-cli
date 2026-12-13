package com.doj0.service;

import java.util.List;
import java.util.UUID;

import com.doj0.domain.model.Discount;
import com.doj0.dto.discount.CreateDiscountDto;
import com.doj0.dto.discount.FilterDiscountDto;
import com.doj0.dto.discount.UpdateDiscountDto;
import com.doj0.exception.DiscountNotFoundException;
import com.doj0.exception.DuplicateDiscountException;
import com.doj0.repository.DiscountRepository;
import com.doj0.validation.DiscountValidator;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DiscountService {

    private final DiscountRepository discountRepository;

    private final DiscountValidator validator;

    public List<Discount> getAllDuiDiscounts() {
        return discountRepository.findAll();
    }

    public List<Discount> getDiscounts(FilterDiscountDto filters) {
        return discountRepository.findDiscounts(filters);
    }

    public Discount getDiscountById(UUID id) {
        return discountRepository.findById(id)
            .orElseThrow(() ->
                new DiscountNotFoundException()
            );
    }

    public Discount createDiscount(CreateDiscountDto dto) {
        validator.validateCreate(dto);

        if (discountRepository.existsByName(
            dto.getName()
        )) {
            throw new DuplicateDiscountException(
                "A Discount with this name already exists"
            );
        }

        return discountRepository.save(
            new Discount(
                UUID.randomUUID(), 
                dto.getName(), 
                dto.getType(), 
                dto.getValue(), 
                dto.getMinimumPurchase(), 
                dto.getActive()
            )
        );
    }

    public Discount updateDiscount(UUID id, UpdateDiscountDto dto) {
        Discount discount = getDiscountById(id);

        validator.validateUpdate(dto);

        if (dto.getName() != null) {
            if (discountRepository.existsByName(
                dto.getName()
            )) {
                throw new DuplicateDiscountException(
                    "A Discount with this name already exists"
                );
            }

            discount.setName(dto.getName());
        }

        if (dto.getType() != null) {
            discount.setType(dto.getType());
        }

        if (dto.getValue() != null) {
            discount.setValue(dto.getValue());
        }

        if (dto.getValue() != null) {
            discount.setValue(dto.getValue());
        }

        if (dto.getMinimumPurchase() != null) {
            discount.setMinimumPurchase(dto.getMinimumPurchase());
        }

        if (dto.getActive() != null) {
            discount.setActive(dto.getActive());
        }

        return discountRepository.save(discount);
    }

    public void deleteDiscount(UUID id) {
        Discount discount = getDiscountById(id);
        discountRepository.delete(discount);
    }
}