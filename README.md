# DietCok

DietCok, İstanbul Beykent Üniversitesi Yazılım Kalite Güvencesi ve Testi dersi kapsamında geliştirdiğimiz web tabanlı bir kalori ve besin takip uygulamasıdır.

Projede yalnızca uygulamanın geliştirilmesine değil, farklı yazılım test türlerinin gerçek bir proje üzerinde uygulanmasına da odaklanılmıştır. Bu nedenle test ve kalite güvencesi süreçleri projenin önemli bir bölümünü oluşturmaktadır.

## Proje Hakkında

Kullanıcılar sisteme kayıt olabilir, günlük kalori ve makro hedeflerini belirleyebilir, öğünlerine besin ekleyebilir ve geçmiş günlerdeki tüketimlerini görüntüleyebilir.

Uygulamada kahvaltı, öğle yemeği, akşam yemeği ve ara öğünler ayrı şekilde takip edilir. Günlük toplam kalori, protein, karbonhidrat ve yağ değerleri sistem tarafından hesaplanır.

## Temel Özellikler

- Kullanıcı kayıt ve giriş işlemleri
- Spring Security ile kimlik doğrulama
- BCrypt ile parola şifreleme
- Günlük kalori ve makro hedefi belirleme
- Öğün bazlı besin ekleme
- Günlük kalori ve makro hesaplama
- Besin arama ve seçim ekranı
- Geçmiş günleri takvim üzerinden görüntüleme
- Aylık kalori ve makro özeti
- Profil ve hedef bilgilerini güncelleme
- Eklenen besinleri silme
- Kullanıcıya ait kayıtlar için erişim kontrolü
- Form ve veri girişlerinde sunucu tarafı doğrulama

## Kullanılan Teknolojiler

### Uygulama

- Java 17
- Spring Boot 3.2
- Spring MVC
- Spring Data JPA
- Spring Security
- Thymeleaf
- MySQL

### Test ve Kalite Güvencesi

- JUnit 5
- Mockito
- MockMvc
- Spring Boot Test
- Spring Security Test
- H2 In-Memory Database
- HtmlUnit
- Selenium WebDriver
- JaCoCo
- GitHub Actions

## Proje Yapısı

Uygulama Controller, Service ve Repository katmanlarından oluşan bir yapı ile geliştirilmiştir.

```text
Controller -> Service -> Repository -> Database
```

Ana kaynak kodları aşağıdaki klasör altında bulunur:

```text
src/main/java/com/calorie/tracker/
├── config
├── controller
├── entity
├── repository
├── security
└── service
```

Testler ise `src/test/java/com/calorie/tracker/` altında test türlerine göre ayrılmıştır.

## Test Süreci

Bu proje Yazılım Kalite Güvencesi ve Testi dersi kapsamında geliştirildiği için test süreci uygulamanın temel parçalarından biri olarak ele alınmıştır.

Projede aşağıdaki test seviyeleri ve yaklaşımları uygulanmıştır:

- Unit Test
- Service Test
- Repository Test
- Controller Test
- Integration Test
- Security Test
- End-to-End Test
- Regression Test

Servis katmanındaki bağımlılıkları izole etmek için **Mockito** kullanılmıştır.

Repository testlerinin ana MySQL veritabanından bağımsız çalışabilmesi için **H2 In-Memory Database** kullanılmıştır.

Controller katmanında HTTP istek ve yanıtlarını test etmek için **MockMvc**, kullanıcı arayüzü kontrollerinde **HtmlUnit**, gerçek tarayıcı üzerinden kullanıcı akışlarını doğrulamak için ise **Selenium WebDriver** kullanılmıştır.

Test tasarımında ayrıca:

- pozitif ve negatif test senaryoları,
- Boundary Value Analysis,
- Equivalence Partitioning,
- hata kayıtları,
- regresyon kontrolleri

uygulanmıştır.

## Test Sonuçları

Projede toplam **40 otomatik test** oluşturulmuştur.

JaCoCo ile gerçekleştirilen kod kapsamı ölçümlerinde aşağıdaki sonuçlar elde edilmiştir:

| Kapsam Türü | Sonuç |
| --- | ---: |
| Class Coverage | **%93.75** |
| Method Coverage | **%73.48** |
| Line Coverage | **%70.72** |
| Branch Coverage | **%16.54** |

Test kapsamı ve sonuçları proje raporunda daha ayrıntılı olarak ele alınmıştır.

## Continuous Integration

Projede testlerin repository güncellemelerinde otomatik olarak çalıştırılması için **GitHub Actions** kullanılmıştır.

CI süreci Java 17 ve Maven ortamında çalışacak şekilde yapılandırılmıştır. Push ve pull request işlemlerinde testler otomatik olarak çalıştırılır ve JaCoCo kapsam çıktıları oluşturulur.

Workflow dosyaları:

```text
.github/workflows/
```

klasörü altında bulunmaktadır.

## Projeyi Çalıştırma

### Gereksinimler

- Java 17 veya üzeri
- MySQL

Veritabanı bağlantı bilgileri ortam değişkenleri üzerinden verilebilir.

```text
DB_URL=jdbc:mysql://localhost:3306/calorietracker?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=<MySQL şifreniz>
```

### Windows CMD

```bash
set DB_PASSWORD=your_mysql_password
mvnw.cmd spring-boot:run
```

### PowerShell

```powershell
$env:DB_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run
```

### macOS / Linux

```bash
export DB_PASSWORD=your_mysql_password
./mvnw spring-boot:run
```

Uygulama çalıştıktan sonra giriş ekranına aşağıdaki adres üzerinden ulaşılabilir:

```text
http://localhost:8080/login
```

## Testleri Çalıştırma

Standart otomatik testleri çalıştırmak için:

```bash
./mvnw test
```

Windows için:

```bash
mvnw.cmd test
```

JaCoCo raporu testlerden sonra aşağıdaki klasörde oluşturulur:

```text
target/site/jacoco/index.html
```

## Selenium E2E Testi

Selenium testi gerçek bir tarayıcı kullandığı için standart test çalıştırmasına dahil edilmemiştir.

Bilgisayarda Google Chrome kuruluysa test ayrıca aşağıdaki komutla çalıştırılabilir:

```bash
./mvnw -De2e=true -Dtest=SeleniumE2ETest test
```

## Proje Raporu

Projenin test süreci, kullanılan test yaklaşımları, test senaryoları, hata kayıtları, regresyon kontrolleri ve kapsam sonuçları detaylı olarak proje raporunda yer almaktadır.

📄 [DietCok Test Raporunu Görüntüle](./DietCok_Test_Raporu.pdf)

## Katkıda Bulunanlar

- Mert Uğur
- Tolga Uslu
