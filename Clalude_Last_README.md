# Pluribus — IWMS Backend & Frontend Dev Notları

Bu dosya, `iwms` backend modülünü yerel ortamda ayağa kaldırmak, test etmek ve yeni özellikleri hayata geçirmek için yapılan çalışmaların özetidir.

---

## Ortam Kurulumu

### Gereksinimler

| Araç | Versiyon |
|---|---|
| Java | 21 |
| Maven (wrapper) | `./mvnw` |
| Docker Desktop | Herhangi güncel |
| Node.js | 18+ |

### Adım Adım Başlatma

```bash
# 1. Docker Container'ı kaldır (PostgreSQL)
cd apps/api/iwms
docker compose up -d

# 2. Backend'i başlat
./mvnw spring-boot:run

# 3. Frontend'i başlat (ayrı terminalde)
cd apps/web
npm install
npm run dev
```

---

## Ortam Değişkenleri

`apps/api/iwms/.env` dosyası oluşturulmalıdır. Örnek içerik:

```env
POSTGRES_DB=iwms
POSTGRES_USER=iwms_user
POSTGRES_PASSWORD=iwms_password
POSTGRES_PORT=5433   # Mac'te 5432 portunu yerel PostgreSQL kullanıyorsa 5433 kullanın

SERVER_PORT=8080

MAIL_HOST=sandbox.smtp.mailtrap.io
MAIL_PORT=2525
MAIL_USERNAME=<mailtrap_kullanici>
MAIL_PASSWORD=<mailtrap_sifre>

JWT_SECRET=<base64_gizli_anahtar>
JWT_EXPIRATION_MS=86400000

APP_BASE_URL=http://localhost:3000
APP_TOKEN_EXPIRATION_MINUTES=30
APP_DEV_MODE=true
APP_MAIL_FROM=noreply@hacettepe.edu.tr

SPRING_PROFILES_ACTIVE=dev
```

> **Not:** Mac'te yerleşik bir PostgreSQL servisi çalışıyorsa `POSTGRES_PORT=5433` kullanın.
> `docker compose up -d` komutu bu portu dinleyecek şekilde ayarlanmıştır.
> Docker `docker-compose.yml` dosyasında `${POSTGRES_PORT}:5432` şeklinde bağlama yapılmaktadır.

---

## Port Çakışması Sorununu Giderme

Mac'te Homebrew ile kurulu PostgreSQL 5432 portunu işgal edebilir. Docker container'ı 5433'ten başlatmak için:

```bash
# .env dosyasında POSTGRES_PORT=5433 olduğundan emin ol
docker compose down && docker compose up -d

# Ardından spring-boot:run çalıştırılınca .env otomatik okunur
./mvnw spring-boot:run
```

`application.yml` içinde `spring.config.import: optional:file:.env[.properties]` ile `.env` dosyası otomatik yüklenmektedir.

---

## Migration Yönetimi

Flyway migration'ları `src/main/resources/db/migration/` altındadır.

| Migration | İçerik |
|---|---|
| `V1` | Kullanıcı/rol tablolarını oluşturur |
| `V2` | Test kullanıcılarını seed'ler |
| `V3` | Profil tablolarını ekler |
| `V4` | `internships` tablosunu ekler |
| `V5` | `internship_documents` tablosunu oluşturur (idempotent) |

### Migration Silme / Temizleme

Flyway, çalışmış migration'ların hash'ini (checksum) veritabanında saklar. Bir `.sql` dosyasını silip backend'i başlatırsanız şu hata gelir:

```
Detected applied migration not resolved locally: "V6"
```

**Düzeltme yöntemi:**

```sql
-- Docker container içinde çalıştırın
docker exec iwms-postgres psql -U iwms_user -d iwms -c \
  "DELETE FROM flyway_schema_history WHERE version IN ('5', '6');"
```

Ardından migration dosyasını silin/düzenleyin ve backend'i yeniden başlatın.

> **Önemli:** Tablo oluşturan bir migration'ı silerseniz, tablo DB'de kalmaya devam eder.
> Dosyayı değiştirmeniz gerekiyorsa `CREATE TABLE IF NOT EXISTS` kullanın.
> Migration sadece veri (seed) içeriyorsa DB'deki kaydı silmek yeterlidir.

---

## Yeni Özellikler

### 1. Staj Belgesi Görüntüleme

Öğrenci, yüklediği belgeyi (REPORT / RESULT) "Görüntüle" butonuyla yeni sekmede açabilir.

**Backend endpoint:**
```
GET /api/student/internship-applications/{internshipId}/documents/{type}/download
```

- JWT auth gerektirir.
- Dosyayı `Content-Disposition: inline` ile döndürür → tarayıcı PDF'i doğrudan gösterir.
- Fiziksel dosyalar `./uploads/internship-documents/{internshipId}/` içinde tutulur.

**Frontend:** `openInternshipDocument(internshipId, type)` fonksiyonu
- Popup blocker'ı bypass etmek için `window.open('', '_blank')` önce açılır, ardından blob içerik yüklenir.

---

### 2. Staj Belgesi Silme

Öğrenci, yüklediği belgeyi 🗑️ butounyla silebilir. Deadline geçmişse buton gizlenir.

**Backend endpoint:**
```
DELETE /api/student/internship-applications/{internshipId}/documents/{type}
```

- Hem veritabanı kaydını hem de disk üzerindeki fiziksel dosyayı siler.
- İşlem sonrasında güncel `InternshipDetailsResponse` döndürür.

**Frontend:** `deleteInternshipDocument(internshipId, type)` fonksiyonu.

---

### 3. `application.yml` Otomatik `.env` Yükleme

`application.yml` başına eklendi:

```yaml
spring:
  config:
    import: optional:file:.env[.properties]
```

Bu sayede IDE'den veya terminal'den `./mvnw spring-boot:run` çalıştırılırken `.env` dosyasını manuel `source` etmeye gerek kalmaz.

---

## Veritabanı Bağlantısı (DBeaver / pgAdmin)

| Alan | Değer |
|---|---|
| Host | `localhost` |
| Port | `5433` (veya `.env`'deki `POSTGRES_PORT`) |
| Database | `iwms` |
| User | `iwms_user` |
| Password | `iwms_password` |

> **Not:** Tablo görünmüyorsa `postgres` veritabanına değil, `iwms` veritabanına bağlandığınızdan emin olun.

---

## Test Komutu

```bash
cd apps/api/iwms
./mvnw test
```

Testlerin geçmesi için Docker container'ın (veritabanının) ayakta olması gerekir.

---

## Klasör Yapısı (Özet)

```
pluribus/
├── apps/
│   ├── api/
│   │   └── iwms/                  ← Spring Boot backend
│   │       ├── src/
│   │       │   └── main/resources/
│   │       │       ├── application.yml
│   │       │       └── db/migration/   ← Flyway SQL dosyaları
│   │       ├── docker-compose.yml      ← PostgreSQL container
│   │       └── .env                    ← Ortam değişkenleri (git'e eklenmez)
│   └── web/                        ← React/Vite frontend
│       └── src/
│           ├── pages/applications/ ← Staj başvuru sayfaları
│           └── services/           ← API servis katmanı
└── README.md                       ← Bu dosya
```
