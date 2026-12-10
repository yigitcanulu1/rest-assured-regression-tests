# Rest Assured ile Servis Otomatik Regresyon Testi

Yazılım Test Mühendisliği dersi proje ödevi. **Java 17 + Maven + JUnit 5 + Rest Assured** ile,
herkese açık örnek servis olan [JSONPlaceholder](https://jsonplaceholder.typicode.com) için yazılmış
otomatik API regresyon testleri.

## Ödev şartları ve karşılıkları

| Şart | Projedeki karşılığı |
|------|---------------------|
| Rest Assured + Java/Maven/JUnit | `pom.xml` |
| Status code kontrolü | Tüm testlerde `.statusCode(...)` |
| Response body içinde beklenen değer kontrolü | `.body("title", equalTo(...))`, JSON şema doğrulaması, POJO eşlemesi |
| X süre altında cevap kontrolü | Tüm testlerde `.time(lessThan(MAX_RESPONSE_TIME_MS))` |
| En az bir GET ve bir POST | `PostsGetTest` (4 test), `PostsPostTest` (2 test) |
| En az birinde request body | `PostsPostTest` — POJO ve ham JSON metni ile |
| Yapay zeka destekli yazılım test mühendisliği sunumu | [`docs/Yazilim_Test_Muhendisligi_Sunum.pptx`](docs/Yazilim_Test_Muhendisligi_Sunum.pptx) |
| Kodun çalıştırılıp gösterilmesi | `mvn clean test` (aşağıda) |

## Testler

| Test sınıfı | İstek | Doğrulamalar |
|-------------|-------|--------------|
| `PostsGetTest` | `GET /posts` | 200, JSON, 100 kayıt, süre |
| `PostsGetTest` | `GET /posts/1` | alan değerleri, JSON şema, POJO eşleme, süre |
| `PostsGetTest` | `GET /posts?userId=1` | 10 kayıt, hepsi `userId=1`, süre |
| `PostsGetTest` | `GET /posts/9999` | 404, boş gövde, süre |
| `PostsPostTest` | `POST /posts` (POJO body) | 201, gönderilen değerler cevapta, süre |
| `PostsPostTest` | `POST /posts` (JSON metin body) | 201, `id = 101`, süre |

## Proje yapısı

```
.
├── pom.xml
├── docs/Yazilim_Test_Muhendisligi_Sunum.pptx
├── .github/workflows/ci.yml                  # her push'ta testleri çalıştırır
└── src/test
    ├── java/com/example/apitest
    │   ├── config/ApiConfig.java             # ayarları okur
    │   ├── base/BaseApiTest.java             # ortak RequestSpecification
    │   ├── model/Post.java                   # veri modeli (POJO)
    │   └── tests/
    │       ├── PostsGetTest.java
    │       └── PostsPostTest.java
    └── resources
        ├── config.properties                 # base.url, max.response.time.ms
        └── schemas/post-schema.json          # JSON şeması
```

## Çalıştırma

Gereksinimler: **JDK 17+**, **Maven 3.9+**, internet bağlantısı.

```bash
mvn clean test
```

Ayarlar komut satırından değiştirilebilir:

```bash
mvn clean test -Dmax.response.time.ms=1500
mvn clean test -Dbase.url=https://jsonplaceholder.typicode.com
```

Tek bir sınıfı çalıştırmak için: `mvn test -Dtest=PostsGetTest`.
Raporlar `target/surefire-reports/` klasörüne yazılır.

## Notlar

- Servis herkese açık ve paylaşıldığı için nadiren yavaşlayabilir; süre sınırı `config.properties` içinden ayarlanır.
- JSONPlaceholder yazma isteklerini gerçekten kaydetmez, sadece kaydedilmiş gibi cevap verir (bu yüzden `id = 101` döner).
