package com.facebook.cachedemo;

import com.facebook.cachedemo.model.Product;
import com.facebook.cachedemo.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CacheDemoApplicationTests {

    @Autowired
    private ProductService productService;

    @Test
    void contextLoads() {
    }

    @Test
    void cacheShouldReturnFasterOnSecondCall() {
        long start1 = System.currentTimeMillis();
        Product first = productService.findById(1L);
        long elapsed1 = System.currentTimeMillis() - start1;

        long start2 = System.currentTimeMillis();
        Product second = productService.findById(1L);
        long elapsed2 = System.currentTimeMillis() - start2;

        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        // Second call should be significantly faster (cached)
        assertThat(elapsed2).isLessThan(elapsed1);
        System.out.printf("First call: %dms | Second call (cached): %dms%n", elapsed1, elapsed2);
    }
}
