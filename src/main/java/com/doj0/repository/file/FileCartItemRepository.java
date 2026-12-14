package com.doj0.repository.file;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.Cart;
import com.doj0.domain.model.CartItem;
import com.doj0.domain.model.Product;
import com.doj0.mapper.file.CartItemFileMapper;
import com.doj0.repository.CartItemRepository;
import com.doj0.repository.CartRepository;
import com.doj0.repository.ProductRepository;

public class FileCartItemRepository
    extends  FileRepository
    implements CartItemRepository {

    private final Path path = Paths.get("data/cartItems.csv");
    private final Path temp = path.resolveSibling("cartItems.tmp");
    private final String FILE_HEADER = "cartId,productId,quantity";

    private final CartItemFileMapper fileMapper; 

    private final CartRepository cartRepository; 
    private final ProductRepository productRepository; 

    public FileCartItemRepository(
        CartItemFileMapper fileMapper,
        CartRepository cartRepository,
        ProductRepository productRepository
    ) {
        this.fileMapper = fileMapper;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        initializeFile(path, FILE_HEADER, "Cart item");
    }

    @Override
    public Map<UUID, List<CartItem>> loadCartItems() {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            
            String line; 
            reader.readLine();

            Map<UUID, Cart> carts = cartRepository.loadCarts();
            Map<UUID, Product> products = productRepository.loadProducts();
            
            Map<UUID, List<CartItem>> cartItems = new HashMap<>();


            while ((line = reader.readLine()) != null) {

                CartItem ci = fileMapper.toCartItem(
                    line, 
                    carts,
                    products 
                );

                UUID cartId = ci.getCart().getId();
                List<CartItem> list = cartItems.getOrDefault(
                    cartId,
                    new ArrayList<>()
                );
                list.add(ci);

                cartItems.put(cartId, list);

            }

            return cartItems;

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to load/read cartItems",
                e
            );
        }    
    }

    private void saveCartItems(
        Map<UUID, List<CartItem>> cartItems
    ) {
        try {
            Files.createDirectories(path.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(
                temp, 
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
            )) {
                
                writer.write(FILE_HEADER);
                writer.newLine();

                for (List<CartItem> list : cartItems.values()) {
                    for (CartItem ci : list) {
                        writer.write(
                            fileMapper.toCsvRow(ci)
                        );
                        writer.newLine();
                    }
                }

            } 

            moveTempToMain(temp, path);
            
        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to save/write cartItems",
                e
            );
        }    
    }

    @Override
    public Map<UUID, CartItem> findCartItems(UUID cartId) {
        List<CartItem> list = loadCartItems().get(cartId);

        Map<UUID, CartItem> cartItems = new HashMap<>();

        if (list == null) {
            return cartItems;
        }

        for (CartItem ci : list) {
            cartItems.put(
                ci.getProduct().getId(), 
                ci
            );
        }

        return cartItems;
    }

    @Override
    public Optional<CartItem> findByCartAndProduct(UUID cartId, UUID productId) {
        return loadCartItems()
            .get(cartId)
            .stream()
            .filter(ci -> 
                ci.getProduct().getId().equals(productId)
            )
            .findFirst();
    }

    @Override
    public CartItem save(UUID cartId, CartItem ci) {
        Map<UUID, List<CartItem>> cartItems = loadCartItems();
        List<CartItem> list = cartItems.getOrDefault(
            cartId,
            new ArrayList<>()
        );

        UUID productId = ci.getProduct().getId();
        list.removeIf(existing ->
            existing.getProduct().getId().equals(productId)
        );
        list.add(ci);
        cartItems.put(cartId, list);
        
        saveCartItems(cartItems);
        
        return  ci; 
    }

    @Override
    public void delete(UUID cartId, CartItem ci) {
        Map<UUID, List<CartItem>> cartItems = loadCartItems();
        List<CartItem> list = cartItems.getOrDefault(
            cartId,
            new ArrayList<>()
        );

        UUID productId = ci.getProduct().getId();
        list.removeIf(existing ->
            existing.getProduct().getId().equals(productId)
        );
        cartItems.put(cartId, list);

        saveCartItems(cartItems);
    }
        
}
