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
import java.util.function.Predicate;

import com.doj0.domain.enums.sort.ProductSortBy;
import com.doj0.domain.enums.sort.SortOrder;
import com.doj0.domain.model.Product;
import com.doj0.dto.product.FilterProductDto;
import com.doj0.mapper.file.ProductFileMapper;
import com.doj0.repository.ProductRepository;
import com.doj0.specification.ProductSpecification;

public class FileProductRepository 
    extends FileRepository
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
        initializeFile(path, FILE_HEADER, "Product");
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
                    writer.newLine();
                }

            }

            moveTempToMain(temp, path);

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
        
        Predicate<Product> predicate = p -> true; 
        Comparator<Product> comparator = ProductSortBy.CREATED_AT
            .getSorter()
            .reversed();
            
        if (filters.getSearch() != null) {
            predicate = predicate.and(
                specification.containsKeyword(filters.getSearch())
            );
        }

        if (filters.getMinPrice() != null) {
            predicate = predicate.and(
                specification.meetsMinPrice(filters.getMinPrice())
            );
        }

        if (filters.getMaxPrice() != null) {
            predicate = predicate.and(
                specification.meetsMaxPrice(filters.getMaxPrice())
            );
        }

        if (Boolean.TRUE.equals(filters.getOutOfStock())) {
            predicate = predicate.and(
                specification.isOutOfStock()
            );
        }

        if (Boolean.TRUE.equals(filters.getLowStock())) {
            predicate = predicate.and(
                specification.isLowOnStock()
            );
        }

        if (Boolean.TRUE.equals(filters.getIsActive())) {
            predicate = predicate.and(
                specification.isActive()
            );
        }

        if (filters.getSortBy() != null) {
            comparator = filters.getSortBy().getSorter();
        }

        if (filters.getSortOrder() != null &&
            filters.getSortOrder() == SortOrder.DESC
        ) {
            comparator = comparator.reversed();
        }

        return findAll()
            .stream()
            .filter(predicate)
            .sorted(comparator)
            .toList();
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
        saveProducts(products);
    }

    @Override
    public boolean existsByName(String name) {
        return findAll().stream()
            .anyMatch(specification.matchesName(name)); 
    }

}
