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
import java.util.UUID;

import com.doj0.domain.model.Sale;
import com.doj0.domain.model.SaleItem;
import com.doj0.mapper.file.SaleItemFileMapper;
import com.doj0.repository.SaleItemRepository;
import com.doj0.repository.SaleRepository;

public class FileSaleItemRepository
    extends FileRepository
    implements SaleItemRepository {

    private final Path path = Paths.get("data/saleItems.csv");
    private final Path temp = path.resolveSibling("saleItems.tmp");
    private final String FILE_HEADER = "saleId,productId,productSku,productName,unitPrice,quantity,lineTotal";

    private SaleItemFileMapper fileMapper;

    private SaleRepository saleRepository;

    public FileSaleItemRepository(
        SaleItemFileMapper fileMapper,
        SaleRepository saleRepository
    ) {
        this.fileMapper = fileMapper;
        this.saleRepository = saleRepository;
        initializeFile(path, FILE_HEADER, "Sale items");
    }


    @Override
    public Map<UUID, List<SaleItem>> loadSaleItems() {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            
            String line; 
            reader.readLine();

            Map<UUID, Sale> sales = saleRepository.loadSales();

            Map<UUID, List<SaleItem>> saleItems = new HashMap<>();

            while ((line = reader.readLine()) != null) {
                SaleItem si = fileMapper.toSaleItem(line, sales);
                UUID saleId = si.getSale().getId();
                List<SaleItem> list = saleItems.getOrDefault(
                    saleId,
                    new ArrayList<>()
                );
                list.add(si);
                saleItems.put(saleId, list);
            }

            return saleItems;

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to load/read sale items",
                e
            );
        }    
    }

    private void saveSaleItems(
        Map<UUID, List<SaleItem>> saleItems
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

                for (List<SaleItem> list : saleItems.values()) {
                    for (SaleItem si : list) {
                        writer.write(
                            fileMapper.toCsvRow(si)
                        );
                        writer.newLine();
                    }
                }
            }

            moveTempToMain(temp, path);

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to save/write sale items",
                e
            );
        }
    }

    @Override
    public List<SaleItem> findSaleItems(UUID saleId) {
        List<SaleItem> items = loadSaleItems().get(saleId);

        if (items == null) {
            return new ArrayList<>();
        }

        return items;
    }

    @Override
    public SaleItem save(UUID saleId, SaleItem saleItem) {
        Map<UUID, List<SaleItem>> saleItems = loadSaleItems();
        List<SaleItem> list = saleItems.getOrDefault(
            saleId,
            new ArrayList<>()
        );
        list.add(saleItem);
        saleItems.put(saleId, list);
        saveSaleItems(saleItems);
        return saleItem;
    }


    @Override
    public List<SaleItem> saveItems(
        UUID saleId, 
        List<SaleItem> items
    ) {
        Map<UUID, List<SaleItem>> saleItems = loadSaleItems();
        saleItems.put(saleId, items);
        saveSaleItems(saleItems);       
        return items;
    }
}
