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
import com.doj0.dto.payment.FilterPaymentDto;
import com.doj0.mapper.file.PaymentFileMapper;
import com.doj0.repository.PaymentRepository;
import com.doj0.sorting.PaymentSorter;
import com.doj0.specification.PaymentSpecification;

public class FilePaymentRepository
    extends  FileRepository
    implements PaymentRepository {
        
    private final Path path = Paths.get("data/payments.csv");
    private final Path temp = path.resolveSibling("payments.tmp");
    private final String FILE_HEADER = "id,method,status,amountTendered,amountDue,changeAmount,paidAt";

    private final PaymentFileMapper fileMapper;
    private final PaymentSpecification specification;
    
    public FilePaymentRepository(
        PaymentFileMapper fileMapper,
        PaymentSpecification specification

    ) {
        this.fileMapper = fileMapper;
        this.specification = specification;
        initializeFile(path, FILE_HEADER, "Payment");
    }

    @Override
    public Map<UUID, Payment> loadPayments() {
        try (BufferedReader reader = Files.newBufferedReader(path)) {

            String line; 
            reader.readLine();

            Map<UUID, Payment> payments = new HashMap<>();

            while ((line = reader.readLine()) != null) {
                Payment p = fileMapper.toPayment(line);
                payments.put(p.getId(), p);
            }

            return payments;

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to load/read payments",
                e
            );
        }
        
    }

    public void savePayments(
        Map<UUID, Payment> payments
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

                for (Payment p : payments.values()) {
                    writer.write(
                        fileMapper.toCsvRow(p)
                    );
                    writer.newLine();
                }
            } 

            moveTempToMain(temp, path);

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to save/write payments",
                e
            );
        }
    }

    @Override
    public List<Payment> findAll() {
        return loadPayments()
            .values()
            .stream()
            .toList();
    }
    
    @Override
    public List<Payment> findPayments(FilterPaymentDto filters) {
        
        Predicate<Payment> predicate = p -> true;
        Comparator<Payment> comparator 
            = PaymentSorter.BY_PAID_AT.reversed();

        if (filters.getMethod() != null) {
            predicate = predicate.and(
                specification.belongsToMethod(filters.getMethod())
            );
        }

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

        return findAll()
            .stream()
            .filter(predicate)
            .sorted(comparator)
            .toList();
    }

    @Override
    public Optional<Payment> findById(UUID id) {
        return findAll()
            .stream()
            .filter(specification.matchesId(id))
            .findFirst();
    }

    @Override
    public Payment save(Payment payment) {
        Map<UUID, Payment> payments = loadPayments();
        payments.put(payment.getId(), payment);
        savePayments(payments);
        return payment;
    }

    @Override
    public void delete(Payment payment) {
        Map<UUID, Payment> payments = loadPayments();
        payments.remove(payment.getId());
    }

}
