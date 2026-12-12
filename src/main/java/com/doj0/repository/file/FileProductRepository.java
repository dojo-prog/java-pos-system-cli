package com.doj0.repository.file;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.doj0.domain.model.Product;
import com.doj0.dto.product.FilterProductDto;
import com.doj0.mapper.file.ProductFileMapper;
import com.doj0.repository.ProductRepository;
import com.doj0.specification.ProductSpecification;

public class FileProductRepository 
    implements ProductRepository  {

    private final Path path = Paths.get("data/products.csv");
    private final Path temp = path.resolveSibling("products.tmp");
    private final String FILE_HEADER = "id,sku,name,description,price,stockQuantity,active,createdAt,updatedAt";

    private final ProductFileMapper fileMapper;
    private final ProductSpecification specification;

    public FileProductRepository(
        ProductFileMapper fileMapper,
        ProductSpecification specification
    ) {
        this.fileMapper = fileMapper;
        this.specification = specification;
        initializeFile();
    }

    @Override
    public Map<UUID, Product> loadProducts() {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            reader.readLine();

            Map<UUID, Product> products = new HashMap<>();

            while ((line = reader.readLine()) != null) {
                Product p = fileMapper.toProduct(line);
                products.put(p.getId(), p);
            }
            
            return products;

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to load/read products",
                e
            );
        }   
    }

    public void saveProducts(Map<UUID, Product> products) {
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

                for (Product p : products.values()) {
                    writer.write(
                        fileMapper.toCsvRow(p)
                    );
                }

            }

            try {
                Files.move(
                    temp, 
                    path, 
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                    temp, 
                    path, 
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to write/save products",
                e
            );
        }
    }

    @Override
    public List<Product> findAll() {
        return loadProducts()
            .values()
            .stream()
            .toList();
    }

    @Override
    public List<Product> findProducts(FilterProductDto filters) {
        return null;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return findAll().stream()
            .filter(specification.matchesId(id))
            .findFirst();
    }

    @Override
    public Product save(Product product) {
        Map<UUID, Product> products = loadProducts();
        products.put(product.getId(), product);
        saveProducts(products);
        return product;
    }

    @Override
    public void delete(Product product) {
        Map<UUID, Product> products = loadProducts();
        products.remove(product.getId());
    }

    @Override
    public boolean existsByName(String name) {
        return findAll().stream()
            .anyMatch(specification.matchesName(name)); 
    }

    // ===

    private void initializeFile() {
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            Files.createDirectories(path.getParent());


            if (Files.notExists(path)) {
                Files.createFile(path);

                writer.write(FILE_HEADER);
                writer.newLine();
            } 

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to initialize products file",
                e
            );
        }

    }

}
