package com.doj0.application;

import java.time.Clock;

import com.doj0.mapper.file.CartFileMapper;
import com.doj0.mapper.file.CartItemFileMapper;
import com.doj0.mapper.file.PaymentFileMapper;
import com.doj0.mapper.file.ProductFileMapper;
import com.doj0.mapper.file.SaleFileMapper;
import com.doj0.mapper.file.SaleItemFileMapper;
import com.doj0.repository.CartItemRepository;
import com.doj0.repository.CartRepository;
import com.doj0.repository.PaymentRepository;
import com.doj0.repository.ProductRepository;
import com.doj0.repository.SaleItemRepository;
import com.doj0.repository.SaleRepository;
import com.doj0.repository.file.FileCartItemRepository;
import com.doj0.repository.file.FileCartRepository;
import com.doj0.repository.file.FilePaymentRepository;
import com.doj0.repository.file.FileProductRepository;
import com.doj0.repository.file.FileSaleItemRepository;
import com.doj0.repository.file.FileSaleRepository;
import com.doj0.service.CartService;
import com.doj0.service.CheckoutService;
import com.doj0.service.PaymentService;
import com.doj0.service.ProductService;
import com.doj0.service.SaleService;
import com.doj0.specification.PaymentSpecification;
import com.doj0.specification.ProductSpecification;
import com.doj0.specification.SaleSpecification;
import com.doj0.ui.CartMenu;
import com.doj0.ui.CheckoutMenu;
import com.doj0.ui.InputReader;
import com.doj0.ui.PosMenu;
import com.doj0.ui.ProductMenu;
import com.doj0.ui.SalesMenu;
import com.doj0.validation.PaymentValidator;
import com.doj0.validation.ProductValidator;

public class POSApplication {

    public static void start() {
        Clock clock = Clock.systemDefaultZone();

        ProductRepository productRepository = new FileProductRepository(
            new ProductFileMapper(),
            new ProductSpecification()
        );

        PaymentRepository paymentRepository = new FilePaymentRepository(
            new PaymentFileMapper(),
            new PaymentSpecification()
        );

        CartRepository cartRepository = new FileCartRepository(
            new CartFileMapper()
        );

        CartItemRepository cartItemRepository =
            new FileCartItemRepository(
                new CartItemFileMapper(),
                cartRepository,
                productRepository
            );

        SaleRepository saleRepository = new FileSaleRepository(
            new SaleFileMapper(),
            new SaleSpecification(),
            paymentRepository
        );

        SaleItemRepository saleItemRepository =
            new FileSaleItemRepository(
                new SaleItemFileMapper(),
                saleRepository
            );

        ProductService productService = new ProductService(
            productRepository,
            new ProductValidator(),
            clock
        );

        PaymentService paymentService = new PaymentService(
            paymentRepository,
            new PaymentValidator(),
            clock
        );

        CartService cartService = new CartService(
            cartRepository,
            cartItemRepository,
            productRepository,
            clock
        );

        SaleService saleService = new SaleService(
            saleRepository,
            saleItemRepository
        );

        CheckoutService checkoutService = new CheckoutService(
            productService,
            cartService,
            saleService,
            paymentService,
            clock
        );

        InputReader input = new InputReader(System.in);

        try {
            new PosMenu(
                input,
                new ProductMenu(input, productService),
                new CartMenu(input, cartService, productService),
                new CheckoutMenu(
                    input,
                    cartService,
                    checkoutService,
                    saleService
                ),
                new SalesMenu(input, saleService)
            ).run();
        } finally {
            input.close();
        }
    }
}
