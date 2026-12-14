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

import com.doj0.domain.enums.sort.SortOrder;
import com.doj0.domain.model.Payment;
import com.doj0.domain.model.Sale;
import com.doj0.dto.sale.FilterSaleDto;
import com.doj0.mapper.file.SaleFileMapper;
import com.doj0.repository.PaymentRepository;
import com.doj0.repository.SaleRepository;
import com.doj0.sorting.SaleSorter;
import com.doj0.specification.SaleSpecification;

public class FileSaleRepository
    extends FileRepository
    implements SaleRepository {

    private final Path path = Paths.get("data/sales.csv");
    private final Path temp = path.resolveSibling("sales.tmp");
    private final String FILE_HEADER = "id,receiptNumber,subtotal,discountAmount,totalAmount,paymentId,status,completedAt";

    private final SaleFileMapper fileMapper;
    private final SaleSpecification specification;
    
    private final PaymentRepository paymentRepository;

    public FileSaleRepository(
        SaleFileMapper fileMapper,
        SaleSpecification specification,
        PaymentRepository paymentRepository
    ) {
        this.fileMapper = fileMapper;
        this.specification = specification;
        this.paymentRepository = paymentRepository;
        initializeFile(path, FILE_HEADER, "Sale");
    }

    @Override
    public Map<UUID, Sale> loadSales() {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            
            String line; 
            reader.readLine();

            Map<UUID, Payment> payments = paymentRepository.loadPayments();

            Map<UUID, Sale> sales = new HashMap<>();

            while ((line = reader.readLine()) != null) {
                Sale s = fileMapper.toSale(line, payments);
                sales.put(s.getId(), s);
            }

            return sales;

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to load/read sales",
                e
            );
        }
    }

    private void saveSales(
        Map<UUID, Sale> sales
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

                for (Sale s : sales.values()) {
                    writer.write(
                        fileMapper.toCsvRow(s)
                    );
                    writer.newLine();
                }
            }
            
            moveTempToMain(temp, path);

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to save/write sales",
                e
            );
        }    
    }
    
    @Override
    public List<Sale> findAllSales() {
        return loadSales()
            .values()
            .stream()
            .toList();
    }
    
    @Override
    public List<Sale> findSales(FilterSaleDto filters) {
        
        Predicate<Sale> predicate = s -> true;
        Comparator<Sale> comparator 
            = SaleSorter.BY_COMPLETED_AT.reversed();

        if (filters.getStatus() != null) {
            predicate = predicate.and(
                specification.belongsToStatus(filters.getStatus())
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

        return findAllSales()
            .stream()
            .filter(predicate)
            .sorted(comparator)
            .toList();   
    }

    @Override
    public Optional<Sale> findSaleById(UUID id) {
        return findAllSales()
            .stream()
            .filter(s -> s.getId().equals(id))
            .findFirst();
    }

    @Override
    public Sale save(Sale sale) {
        Map<UUID, Sale> sales = loadSales();
        sales.put(sale.getId(), sale);
        saveSales(sales);
        return sale;
    }
        
}
