package com.doj0.repository.file;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.Cart;
import com.doj0.mapper.file.CartFileMapper;
import com.doj0.repository.CartRepository;

public class FileCartRepository
    extends FileRepository
    implements CartRepository {

    private final Path path = Paths.get("data/carts.csv");
    private final Path temp = path.resolveSibling("carts.tmp");
    private final String FILE_HEADER = "id,createdAt,updatedAt,checkedOut";

    private final CartFileMapper fileMapper; 
    
    public FileCartRepository(
        CartFileMapper fileMapper
    ) {
        this.fileMapper = fileMapper;
        initializeFile(path, FILE_HEADER, "Cart");
    }

    @Override
    public Map<UUID, Cart> loadCarts() {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            
            String line; 
            reader.readLine();

            Map<UUID, Cart> carts = new HashMap<>();

            while ((line = reader.readLine()) != null) {
                Cart c = fileMapper.toCart(line);
                carts.put(c.getId(), c);
            }

            return carts;

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to load/read carts",
                e
            );
        }    
    }

    public void saveCarts(
        Map<UUID, Cart> carts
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

                for (Cart c : carts.values()) {
                    writer.write(
                        fileMapper.toCsvRow(c)
                    );
                    writer.newLine();
                }

            }

            moveTempToMain(temp, path);

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to save/write carts",
                e
            );
        }           
    }

    @Override
    public List<Cart> findAllCarts() {
        return loadCarts()
            .values()
            .stream()
            .sorted(
                Comparator.comparing(Cart::getCreatedAt)
                    .reversed()
            )   
            .toList();
    }

    @Override
    public Optional<Cart> findById(UUID id) {
        return findAllCarts()
            .stream()
            .filter(c -> c.getId().equals(id)) 
            .findFirst();
    }

    @Override
    public Cart save(Cart cart) {
        Map<UUID, Cart> carts = loadCarts();
        carts.put(cart.getId(), cart);
        saveCarts(carts);
        return cart;
    }

    @Override
    public Optional<Cart> findLatestCart() {
        return findAllCarts()
            .stream()
            .filter(c -> c.isCheckedOut() == false) 
            .findFirst();
    }

}
