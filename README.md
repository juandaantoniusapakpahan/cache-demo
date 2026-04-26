# Cache Demo - Spring Boot 3.x

Project Spring Boot sederhana yang mendemonstrasikan implementasi **Spring Cache** dengan provider **Caffeine**.

## Teknologi

| Komponen | Versi |
|---|---|
| Java | 21 |
| Spring Boot | 3.2.5 |
| Cache Provider | Caffeine |
| Build Tool | Maven |

## Struktur Project

```
cache-demo/
├── src/main/java/com/facebook/cachedemo/
│   ├── CacheDemoApplication.java       # Entry point + @EnableCaching
│   ├── controller/
│   │   └── ProductController.java      # REST API endpoints
│   ├── model/
│   │   └── Product.java                # Model data
│   └── service/
│       └── ProductService.java         # Business logic + anotasi cache
├── src/main/resources/
│   └── application.properties          # Konfigurasi app & cache
└── pom.xml
```

## Konfigurasi Cache (`application.properties`)

```properties
spring.cache.type=caffeine
spring.cache.caffeine.spec=maximumSize=100,expireAfterWrite=60s
spring.cache.cache-names=products,users
```

- `maximumSize=100` — maksimal 100 entry per cache
- `expireAfterWrite=60s` — entry kedaluwarsa 60 detik setelah ditulis

## Anotasi Cache yang Digunakan

| Anotasi | Kegunaan |
|---|---|
| `@EnableCaching` | Mengaktifkan fitur cache di aplikasi |
| `@Cacheable` | Simpan hasil method ke cache; skip eksekusi jika key sudah ada |
| `@CachePut` | Selalu eksekusi method dan update cache dengan hasil baru |
| `@CacheEvict` | Hapus entry cache (per key atau semua entry) |

## Cara Menjalankan

### Prasyarat
- Java 21
- Maven 3.6+

### Build & Run

```bash
cd cache-demo

# Build project
mvn clean package

# Jalankan aplikasi
mvn spring-boot:run
```

Aplikasi berjalan di `http://localhost:8080`

## API Endpoints

### Get semua produk
```bash
GET /api/products
```

**Pertama kali** — lambat (~1 detik, query ke "DB")
**Kedua kali** — instan (dari cache)

### Get produk by ID
```bash
GET /api/products/{id}
```

### Tambah produk baru
```bash
POST /api/products
Content-Type: application/json

{
  "name": "Keyboard",
  "category": "Electronics",
  "price": 89.99
}
```

### Update produk (evict cache key tersebut)
```bash
PUT /api/products/{id}
Content-Type: application/json

{
  "name": "Keyboard Mechanical",
  "category": "Electronics",
  "price": 129.99
}
```

### Hapus produk (evict semua cache)
```bash
DELETE /api/products/{id}
```

## Cara Membuktikan Cache Bekerja

1. **Pertama**, panggil `GET /api/products/1` — perhatikan log `[DB] Executing slow query...` dan response ~1 detik.
2. **Kedua**, panggil lagi `GET /api/products/1` — response instan, tidak ada log DB.
3. **Update** produk via `PUT /api/products/1` — cache untuk id=1 di-evict.
4. **Panggil lagi** `GET /api/products/1` — lambat lagi karena cache kosong.

## Monitoring Cache via Actuator

```bash
# Lihat daftar cache
GET http://localhost:8080/actuator/caches

# Lihat detail cache tertentu
GET http://localhost:8080/actuator/caches/products
```

## Menjalankan Tests

```bash
mvn test
```

Test `cacheShouldReturnFasterOnSecondCall` membuktikan bahwa call kedua jauh lebih cepat karena menggunakan cache.
