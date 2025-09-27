package com.example.product.service;

import com.example.product.model.Product;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;

import javax.enterprise.context.ApplicationScoped;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@ApplicationScoped
public class ProductService {
    private final ConcurrentHashMap<Integer, Product> repo = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(0);

    public Uni<Product> create(Product product) {
        return Uni.createFrom().item(() -> {
            int id = idGenerator.incrementAndGet();
            product.setId(id);
            repo.put(id, copy(product));
            return copy(product);
        });
    }

    public Multi<Product> listAll() {
        return Multi.createFrom().iterable(() -> repo.values().stream()
                .sorted(Comparator.comparing(Product::getId))
                .map(this::copy)
                .iterator());
    }

    public Uni<Product> findById(Integer id) {
        return Uni.createFrom().item(() -> {
            Product p = repo.get(id);
            return p == null ? null : copy(p);
        });
    }

    public Uni<Product> update(Integer id, Product update) {
        return Uni.createFrom().item(() -> {
            Product existing = repo.get(id);
            if (existing == null) return null;
            existing.setName(update.getName());
            existing.setDescription(update.getDescription());
            existing.setPrice(update.getPrice());
            existing.setQuantity(update.getQuantity());
            repo.put(id, copy(existing));
            return copy(existing);
        });
    }

    public Uni<Boolean> delete(Integer id) {
        return Uni.createFrom().item(() -> repo.remove(id) != null);
    }

    public Uni<Boolean> checkStock(Integer id, int count) {
        return findById(id).map(p -> p != null && p.getQuantity() >= count);
    }

    public Uni<List<Product>> findAllSortedByPriceAsc() {
        return Uni.createFrom().item(() -> {
            List<Product> list = new ArrayList<>(repo.values());
            list.sort(Comparator.comparing(Product::getPrice));
            List<Product> copies = new ArrayList<>();
            for (Product p : list) copies.add(copy(p));
            return copies;
        });
    }

    private Product copy(Product p) {
        if (p == null) return null;
        return new Product(p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.getQuantity());
    }
}
