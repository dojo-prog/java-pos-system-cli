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
import java.util.stream.Stream;

import com.doj0.domain.enums.sort.SortOrder;
import com.doj0.domain.model.Discount;
import com.doj0.dto.discount.FilterDiscountDto;
import com.doj0.mapper.file.DiscountFileMapper;
import com.doj0.repository.DiscountRepository;
import com.doj0.specification.DiscountSpecification;

public class FileDiscountRepository 
    extends FileRepository 
    implements DiscountRepository {

    private final Path path = Paths.get("data/discounts.csv");
    private final Path temp = path.resolveSibling("discounts.tmp");
    private final String FILE_HEADER = "id,name,type,value,minimumPurchase,active";

    private final DiscountFileMapper fileMapper;
    private final DiscountSpecification specification;

    public FileDiscountRepository(
        DiscountFileMapper fileMapper,
        DiscountSpecification specification
    ) {
        this.fileMapper = fileMapper;
        this.specification = specification;
        initializeFile(path, FILE_HEADER, "Discount");
    } 

    @Override
    public Map<UUID, Discount> loadDiscounts() {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            
            String line; 
            reader.readLine();

            Map<UUID, Discount> discounts = new HashMap<>();

            while ((line = reader.readLine()) != null) {
                Discount d = fileMapper.toDiscount(line);
                discounts.put(d.getId(), d);
            }

            return discounts;

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to load/read discounts",
                e
            );
        }   
    }

    public void saveDiscounts(
        Map<UUID, Discount> discounts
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

                for (Discount d : discounts.values()) {
                    writer.write(
                        fileMapper.toCsvRow(d)
                    );
                    writer.newLine();
                }

            }

            moveTempToMain(temp, path);

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to save/write products",
                e
            );
        }           
    }


    @Override
    public List<Discount> findAll() {
        return loadDiscounts()
            .values()
            .stream()
            .toList();
    }

    @Override
    public List<Discount> findDiscounts(
        FilterDiscountDto filters
    ) {
        Predicate<Discount> predicate = d -> true;
        Comparator<Discount> sorter = null;

        if (filters.getSearch() != null && 
            !filters.getSearch().isBlank()
        ) {
            predicate = predicate.and(
                specification.containsKeyword(filters.getSearch())
            );    
        }

        if (filters.getType() != null) {
            predicate = predicate.and(
                specification.belongsToType(filters.getType())
            );
        }

        if (filters.getMinValue() != null) {
            predicate = predicate.and(
                specification.meetsMinValue(filters.getMinValue())
            );
        }

        if (filters.getMaxValue() != null) {
            predicate = predicate.and(
                specification.meetsMaxValue(filters.getMaxValue())
            );
        }

        if (Boolean.TRUE.equals(filters.getIsActive())) {
            predicate = predicate.and(
                specification.isActive()
            );
        }

        Stream<Discount> stream = findAll().stream()
            .filter(predicate);

        if (filters.getSortBy() != null) {
            sorter = filters.getSortBy().getSorter();
            
            if (filters.getSortOrder() != null &&
                filters.getSortOrder() == SortOrder.DESC
            ) {
                sorter = sorter.reversed();                
            }
        }

        if (sorter != null) {
            stream = stream.sorted(sorter);
        }

        return stream.toList();

    }

    @Override
    public Optional<Discount> findById(UUID id) {
        return findAll().stream()
            .filter(specification.matchesId(id))
            .findFirst();
    }

    @Override
    public Discount save(Discount discount) {
        Map<UUID, Discount> discounts = loadDiscounts();
        discounts.put(discount.getId(), discount);
        saveDiscounts(discounts);
        return discount;
    }

    @Override
    public void delete(Discount discount) {
        Map<UUID, Discount> discounts = loadDiscounts();
        discounts.remove(discount.getId());
        saveDiscounts(discounts);
    }

    @Override
    public boolean existsByName(String name) {
        return findAll().stream()
            .anyMatch(specification.matchesName(name));
    }

}
