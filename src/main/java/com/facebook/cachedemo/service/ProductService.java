package com.facebook.cachedemo.service;

import com.facebook.cachedemo.exception.ResourceNotFoundException;
import com.facebook.cachedemo.model.Product;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ProductService {

    // Simulated in-memory "database"
    private final Map<Long, Product> database = new ConcurrentHashMap<>();
    private long idCounter = 1;

    public ProductService() {
        database.put(1L, new Product(1L, "Laptop", "Electronics", 1299.99));
        database.put(2L, new Product(2L, "Headphones", "Electronics", 199.99));
        database.put(3L, new Product(3L, "Desk Chair", "Furniture", 399.99));
        idCounter = 4;
    }

    /**
     * @Cacheable: hasil method disimpan di cache dengan key = id.
     * Jika id sudah ada di cache, method tidak dieksekusi ulang.
     */
    @Cacheable(value = "products", key = "#id")
    public Product findById(Long id) {
        simulateSlowQuery();
        Product product = database.get(id);
        if (product == null) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        return product;
    }

    /**
     * @Cacheable: cache seluruh list produk.
     */
    @Cacheable(value = "products", key = "'all'")
    public List<Product> findAll() {
        simulateSlowQuery();
        return new ArrayList<>(database.values());
    }

    /**
     * @Caching: kombinasi @CachePut untuk key id baru + @CacheEvict untuk key 'all'
     * agar findAll() tidak return data stale setelah ada produk baru.
     */
    @Caching(
        put = @CachePut(value = "products", key = "#result.id"),
        evict = @CacheEvict(value = "products", key = "'all'")
    )
    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idCounter++);
        }
        database.put(product.getId(), product);
        return product;
    }

    /**
     * @Caching: evict cache key id + key 'all' agar findAll() ikut refresh.
     */
    @Caching(evict = {
        @CacheEvict(value = "products", key = "#id"),
        @CacheEvict(value = "products", key = "'all'")
    })
    public Product update(Long id, Product updated) {
        Product existing = database.get(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setPrice(updated.getPrice());
        return existing;
    }

    /**
     * @CacheEvict: hapus semua entry di cache "products" saat ada penghapusan.
     */
    @CacheEvict(value = "products", allEntries = true)
    public void delete(Long id) {
        if (database.remove(id) == null) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
    }

    private void simulateSlowQuery() {
        try {
            System.out.println("[DB] Executing slow query...");
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
