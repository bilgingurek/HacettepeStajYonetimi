# Pluribus — IWMS

**Internship Workflow Management System**  
Hacettepe Üniversitesi BBM384 kapsamında geliştirilen staj iş akışı yönetim sistemi.

Öğrenciler, koordinatörler, danışmanlar, öğretim görevlileri ve adminlerin staj sürecini uçtan uca yönetmesini sağlar: başvuru, kural motoru doğrulaması, belge yükleme, inceleme/onay, bildirimler, anketler ve istatistikler.

---

## İçindekiler

- [Teknoloji Stack'i](#teknoloji-stacki)
- [Proje Yapısı](#proje-yapısı)
- [Özellikler](#özellikler)
- [Kullanıcı Rolleri](#kullanıcı-rolleri)
- [Hızlı Başlangıç](#hızlı-başlangıç)
- [Yerel Geliştirme Ortamı](#yerel-geliştirme-ortamı)
- [Docker ile Tam Stack](#docker-ile-tam-stack)
- [Ortam Değişkenleri](#ortam-değişkenleri)
- [API Dokümantasyonu](#api-dokümantasyonu)
- [Önemli Endpoint'ler](#önemli-endpointler)
- [Veritabanı Modeli](#veritabanı-modeli)
- [Testler](#testler)
- [Mimari Kararlar](#mimari-kararlar)

---

## Teknoloji Stack'i

### Backend

| | Teknoloji | Versiyon |
|---|---|---|
| Dil | Java | 17 |
| Framework | Spring Boot | 3.5.11 |
| ORM | Spring Data JPA / Hibernate | — |
| Veritabanı | PostgreSQL | 16 |
| Test DB | H2 (in-memory) | — |
| Migration | Flyway | — |
| Güvenlik | Spring Security + JWT (jjwt) | 0.12.6 |
| API Docs | springdoc-openapi | 2.8.16 |
| E-posta | Spring Mail (SMTP) | — |
| Excel | Apache POI | 5.3.0 |
| Utility | Lombok | 1.18.38 |
| Build | Maven Wrapper (`./mvnw`) | — |

### Frontend

| | Teknoloji | Versiyon |
|---|---|---|
| Dil | TypeScript | ~5.9.3 |
| UI Library | React | ^19.2.0 |
| Build Tool | Vite | ^7.3.1 |
| Routing | react-router-dom | ^7.13.1 |
| Server State | TanStack Query | ^5.90.21 |
| Form | react-hook-form + zod | — |
| Stil | Tailwind CSS 3 + lucide-react | — |
| i18n | i18next + react-i18next | TR / EN |
| Paket Yöneticisi | npm | — |

### Altyapı

| | Teknoloji |
|---|---|
| Konteyner | Docker + Docker Compose |
| Prod Web Sunucusu | nginx:alpine |
| Docker Image (API) | eclipse-temurin:21-jre-alpine |
| Docker Image (Web) | node:22-alpine → nginx:alpine |

---

## Proje Yapısı

```
pluribus/
├── apps/
│   ├── api/
│   │   └── iwms/                         # Spring Boot backend
│   │       ├── src/main/java/com/pluribus/iwms/
│   │       │   ├── auth/                 # JWT auth, password reset, supervisor OTP
│   │       │   ├── student/              # Öğrenci profili ve uygunluk
│   │       │   ├── coordinator/          # Dönem yönetimi, öğrenci import
│   │       │   ├── supervisor/           # Danışman profili
│   │       │   ├── user/                 # Öğretim görevlisi profili
│   │       │   ├── internship/           # Başvuru, belgeler, inceleme, geçmiş
│   │       │   ├── internshipannouncement/ # Staj duyuruları
│   │       │   ├── company/              # Şirket ve sektör
│   │       │   ├── notification/         # Çoklu alıcı bildirimleri
│   │       │   ├── rules/                # Kural motoru
│   │       │   ├── survey/               # Anket modülü
│   │       │   ├── faq/                  # Sık sorulan sorular
│   │       │   ├── statistics/           # Dashboard istatistikleri
│   │       │   ├── profile/              # Oturum profil bilgisi
│   │       │   └── common/               # Security, exception, audit (AOP)
│   │       ├── src/main/resources/
│   │       │   ├── application.yml       # Ana konfigürasyon
│   │       │   └── db/migration/         # Flyway (V1–V26)
│   │       └── src/test/                 # Unit + Integration testler
│   └── web/                              # React + Vite frontend
│       ├── src/
│       │   ├── app/                      # AppRouter, RoleProtectedRoute
│       │   ├── components/               # Button, InputField, SelectField…
│       │   ├── features/                 # Auth context, kural motoru, anket…
│       │   ├── pages/                    # Sayfa bileşenleri (rol bazlı)
│       │   ├── services/                 # API servis fonksiyonları
│       │   ├── types/                    # TypeScript tipleri
│       │   └── i18n/                     # en/ ve tr/ namespace JSON'ları
│       ├── Dockerfile
│       └── vite.config.ts
├── infra/
│   └── docker/postgres/init/             # PostgreSQL init scriptleri
├── docker-compose.yml                    # Tam stack (postgres + api + web)
├── .env                                  # Docker Compose ortam değişkenleri
└── README.md
```

---

## Özellikler

### Staj Yönetimi
- Öğrenci başvurusu oluşturma, düzenleme ve gönderme
- Staj belgesi yükleme (PDF — rapor ve sonuç)
- Koordinatör/öğretim görevlisi inceleme ve karar (onayla / reddet / revizyon iste)
- Supervisor değerlendirme formu
- Staj geçmişi ve sonuç takibi

### Kural Motoru
Başvuruların otomatik olarak doğrulandığı parametrik kural sistemi:

| Kural | Açıklama |
|---|---|
| `MinimumDurationRule` | Minimum staj süresi kontrolü |
| `NoFirstYearInternshipRule` | 1. sınıf öğrencisi engeli |
| `DuplicateOrganizationRule` | Aynı şirkette tekrar staj engeli |
| `DeadlineSubmissionWindowRule` | Teslim penceresi kontrolü |
| `RequiredDocumentsRule` | Zorunlu belge varlık kontrolü |
| `EnglishReportRule` | İngilizce rapor zorunluluğu |

Kurallar `APPLICATION`, `DOCUMENT_SUBMISSION` ve `FINAL_EVALUATION` fazlarında `BLOCKING` veya `WARNING` önem derecesiyle çalışır. Admin panelinden parametreler değiştirilebilir.

### Bildirim Sistemi
- Koordinatör/admin, tek veya çoklu öğrenciye bildirim gönderebilir
- **Dispatch Group** — toplu gönderim grubu: tek bir API çağrısıyla güncelleme/silme
- Öğrenci tarafında okundu/okunmadı takibi ve filtre sekmeleri (Tümü / Okunmamış / Okunmuş)
- Öğrenci kendi bildirimini silebilir

### Kullanıcı Yönetimi
- E-posta tabanlı hesap aktivasyonu (link ile)
- Şifre sıfırlama akışı
- Supervisor için OTP (e-posta kodu) ile giriş
- Excel ile toplu öğrenci kaydı (Apache POI)
- Rol bazlı erişim kontrolü (`@PreAuthorize`)

### Duyurular ve SSS
- Staj ilanları (public görünüm + admin CRUD)
- Sık sorulan sorular yönetimi

### Anket Modülü
- Admin/koordinatör anket ve soru oluşturur
- Öğrenciler staj başına tek bir anket doldurabilir (anonim tasarım)
- Çoktan seçmeli, puanlama ve metin tipi sorular
- İstatistik görünümü

### Denetim Kaydı (Audit Log)
- `@Auditable` AOP anotasyonu ile kritik işlemler otomatik kaydedilir
- Login, logout, şifre belirleme, bildirim CRUD, staj inceleme

### İstatistik Dashboard
- Koordinatör ve admin için aggregate metrikler
- Toplam staj, bekleyen inceleme, ihlalli başvuru, uyumluluk skoru

---

## Kullanıcı Rolleri

| Rol | Açıklama | Ana İşlemler |
|---|---|---|
| `STUDENT` | Öğrenci | Başvuru oluştur, belge yükle, bildirim al, anket doldur |
| `COORDINATOR` | Koordinatör | Staj dönemleri, öğrenci import, inceleme, bildirim gönder |
| `TEACHING_ASSISTANT` | Öğretim Görevlisi | Başvuru inceleme (koordinatörle paylaşımlı) |
| `SUPERVISOR` | Danışman | Atanmış öğrenci değerlendirmesi (OTP ile giriş) |
| `ADMIN` | Yönetici | Duyurular, kural yapılandırma, anket, audit log |

### Giriş Akışları

**Standart kullanıcı (STUDENT / COORDINATOR / ADMIN / TA):**
```
POST /api/auth/initiate          → aktivasyon e-postası gönderilir
GET  /api/auth/verify?token=...  → token doğrulama
POST /api/auth/set-password      → ilk şifre belirleme
POST /api/auth/login             → JWT alınır
```

**Supervisor (OTP):**
```
POST /api/auth/supervisor/request-code  → e-postaya OTP gönderilir
POST /api/auth/supervisor/login         → e-posta + kod ile JWT alınır
```

---

## Hızlı Başlangıç

### Gereksinimler

- [Java 17+](https://adoptium.net/)
- [Node.js 18+](https://nodejs.org/)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- Maven Wrapper (`./mvnw` — repo içinde mevcut)

---

## Yerel Geliştirme Ortamı

### 1. PostgreSQL'i başlat

```bash
cd apps/api/iwms

# .env dosyası oluştur (örnek aşağıda)
cp ../../..env .env   # veya elle oluştur

docker compose up -d
```

### 2. Backend'i başlat

```bash
cd apps/api/iwms
./mvnw spring-boot:run
# API → http://localhost:8080
# Swagger → http://localhost:8080/swagger-ui.html
```

### 3. Frontend'i başlat

```bash
cd apps/web
npm install
npm run dev
# → http://localhost:5173
```

> `VITE_API_BASE_URL` tanımlanmazsa frontend varsayılan olarak `http://localhost:8080` kullanır.

---

## Docker ile Tam Stack

Kök dizindeki `docker-compose.yml` üç servisi birlikte başlatır:

```bash
# .env dosyasını hazırla (örnek değerler aşağıda)
docker compose up -d --build

# Servisler:
# PostgreSQL  → localhost:${POSTGRES_PORT}
# API         → http://localhost:8080
# Web         → http://localhost:3000
```

Logları takip etmek için:

```bash
docker compose logs -f api
docker compose logs -f web
```

---

## Ortam Değişkenleri

### Kök `.env` (Docker Compose + Backend)

```dotenv
# PostgreSQL
POSTGRES_DB=pluribus
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres123
POSTGRES_PORT=5432

# JWT (üretimde uzun rastgele string kullanın)
JWT_SECRET=pluribus-dev-change-in-prod-min-32-chars-ok
JWT_EXPIRATION_MS=86400000

# E-posta (yerel geliştirme için Mailtrap / MailHog)
MAIL_HOST=mailhog
MAIL_PORT=1025
MAIL_USERNAME=test
MAIL_PASSWORD=test
APP_MAIL_FROM=noreply@pluribus.local

# Uygulama
APP_BASE_URL=http://localhost
APP_FRONTEND_URL=http://localhost:5173
APP_TOKEN_EXPIRATION_MINUTES=60
APP_DEV_MODE=true

# Belge yükleme son tarihi
APP_DOCUMENTS_DEADLINE_ENFORCED=false
APP_DOCUMENTS_DEADLINE_DAYS_AFTER_END=14
```

### Frontend `.env` (isteğe bağlı)

```dotenv
VITE_API_BASE_URL=http://localhost:8080
```

> `APP_DEV_MODE=true` iken bazı güvenlik kontrolleri gevşetilir (yerel test kolaylığı).

---

## API Dokümantasyonu

Backend çalışırken Swagger UI'ya şuradan erişilebilir:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON şeması:

```
http://localhost:8080/v3/api-docs
```

---

## Önemli Endpoint'ler

### Auth — `/api/auth`

| Method | Path | Yetki | Açıklama |
|---|---|---|---|
| POST | `/initiate` | Public | Hesap aktivasyon e-postası gönder |
| GET | `/verify` | Public | Aktivasyon token doğrula |
| POST | `/set-password` | Public | İlk şifre belirle |
| POST | `/login` | Public | JWT al |
| GET | `/me` | Authenticated | Oturum bilgisi |
| POST | `/forgot-password` | Public | Şifre sıfırlama |
| POST | `/supervisor/request-code` | Public | Supervisor OTP gönder |
| POST | `/supervisor/login` | Public | Supervisor JWT al |
| POST | `/logout` | Authenticated | Token blacklist'e ekle |

### Öğrenci Staj — `/api/student/internship-applications`

| Method | Path | Açıklama |
|---|---|---|
| GET | `/overview` | Başvuru özeti |
| POST | `/draft` | Yeni taslak oluştur |
| GET/PUT | `/{id}` | Başvuru görüntüle/güncelle |
| POST | `/{id}/documents/{type}` | Belge yükle (PDF) |
| GET | `/{id}/documents/{type}/download` | Belge indir |
| DELETE | `/{id}/documents/{type}` | Belge sil |
| POST | `/{id}/submit` | Başvuruyu gönder |

### İnceleme — `/api/review/internship-applications`

| Method | Path | Yetki |
|---|---|---|
| GET | `/` | COORDINATOR, TA |
| GET | `/{id}` | COORDINATOR, TA |
| POST | `/{id}/review` | COORDINATOR, TA |

### Koordinatör Dönem Yönetimi — `/api/coordinator/periods`

| Method | Path | Açıklama |
|---|---|---|
| GET | `/` | Tüm dönemler |
| GET | `/active` | Aktif dönemler |
| POST | `/` | Yeni dönem oluştur |
| PATCH | `/{id}/deadline` | Son tarihi güncelle |
| PATCH | `/{id}/deactivate` | Dönemi devre dışı bırak |
| DELETE | `/{id}` | Dönemi sil |

### Bildirimler — `/api/notifications`

| Method | Path | Yetki | Açıklama |
|---|---|---|---|
| POST | `/` | ADMIN, COORDINATOR | Çoklu alıcıya bildirim gönder |
| GET | `/me` | STUDENT | Kendi bildirimlerini listele |
| PATCH | `/{id}/read` | STUDENT | Okundu işaretle |
| DELETE | `/{id}` | STUDENT | Bildirimi sil |
| GET | `/created` | ADMIN, COORDINATOR | Gönderilen bildirimleri listele |
| PUT | `/dispatch/{groupId}` | ADMIN, COORDINATOR | Dispatch grubunu güncelle |
| DELETE | `/dispatch/{groupId}` | ADMIN, COORDINATOR | Dispatch grubunu sil |
| GET | `/recipients/students` | ADMIN, COORDINATOR | Alıcı öğrenci listesi |

### Diğer Önemli Prefix'ler

| Prefix | Açıklama |
|---|---|
| `/api/internship-announcements` | Staj duyuruları (GET public) |
| `/api/coordinator/students/import` | Excel öğrenci import |
| `/api/coordinator/statistics` | İstatistik verileri |
| `/api/rules/configs` | Kural motoru yapılandırması |
| `/api/rules/evaluations/{internshipId}` | İhlal sonuçları |
| `/api/student/surveys` | Öğrenci anket doldurma |
| `/api/admin/surveys` | Admin anket yönetimi |
| `/api/faqs` | SSS |
| `/api/profile/me` | Oturum profili |
| `/api/health` | Sağlık kontrolü |

---

## Veritabanı Modeli

Flyway migration'ları **V1–V26** arası sıralı çalışır.

### Ana Tablolar

```
users                     — Tüm kullanıcı hesapları
  └── user_roles          — Kullanıcı-rol bağlantısı
  └── roles               — ADMIN / STUDENT / COORDINATOR / …

student_profiles          — Öğrenci numarası, bölüm, sınıf, uygunluk
coordinator_profiles      — Koordinatör profili
supervisor_profiles       — Danışman profili
teaching_assistant_profiles
admin_profiles

internships               — Staj başvurusu (durum makinesi)
  └── internship_documents — REPORT / RESULT PDF'leri
  └── internship_reviews  — Koordinatör/TA kararları
  └── internship_evaluations — Supervisor değerlendirmesi

internship_periods        — Akademik dönem + teslim penceresi
companies                 — Şirket kayıtları
company_sectors           — Sektör sınıflandırması

notifications             — Öğrenci bildirimleri (dispatch_group_id ile gruplu)

rule_configs              — Kural motoru parametreleri (GLOBAL / PERIOD scope)
rule_violations           — Başvuru bazlı ihlal kayıtları

surveys                   → survey_questions → survey_question_options
survey_submissions        → survey_answers

internship_announcements  — Staj duyuruları
faqs                      — Sık sorulan sorular

audit_logs                — Sistem denetim kayıtları
blacklisted_tokens        — Logout edilen JWT'ler
password_reset_tokens     — Şifre sıfırlama
supervisor_access_codes   — Supervisor OTP
```

### Staj Durum Makinesi

```
DRAFT
  └─→ SUBMITTED
        ├─→ RULE_CHECK_FAILED        (kural motoru başarısız)
        ├─→ WAITING_COMPANY_CONFIRMATION
        ├─→ WAITING_DOCUMENTS
        └─→ UNDER_REVIEW
              ├─→ REVISION_REQUIRED  (düzeltme iste)
              ├─→ REJECTED
              └─→ APPROVED
                    └─→ COMPLETED
```

---

## Testler

Proje ~70 test sınıfına sahiptir, katmanlı yapıda organize edilmiştir:

| Tür | Annotation | Kapsam |
|---|---|---|
| Unit | JUnit + Mockito | Service, rule, mapper sınıfları |
| Security | `@WebMvcTest` + `@WithMockUser` | Controller güvenlik kuralları |
| Integration (API) | `@SpringBootTest` + MockMvc | Tam HTTP istek/yanıt döngüsü |
| Integration (Repo) | `@DataJpaTest` | JPA sorguları |
| Smoke | `@SpringBootTest` | Uygulama context yüklemesi |

Test profili `application-test.yml` → H2 in-memory, Flyway kapalı, `ddl-auto: create-drop`.

```bash
# Tüm testleri çalıştır
cd apps/api/iwms
./mvnw test

# Belirli bir test sınıfı
./mvnw test -Dtest=StudentNotificationServiceTest

# Test raporları
target/surefire-reports/
```

---

## Mimari Kararlar

### JWT Stateless Auth
Token'lar `localStorage`'da tutulur; logout sonrası `blacklisted_tokens` tablosuna yazılır. `JwtAuthFilter` her istekte token geçerliliğini ve blacklist durumunu kontrol eder.

### Dispatch Group Bildirimleri
Tek bir API isteğiyle birden fazla öğrenciye bildirim gönderildiğinde tüm kayıtlar aynı `dispatch_group_id` UUID'sini taşır. Bu sayede koordinatör, mesajı toplu olarak güncelleyebilir veya silebilir.

### Kural Motoru Fazları
Kurallar belirli fazlarda (`APPLICATION`, `DOCUMENT_SUBMISSION`, `FINAL_EVALUATION`) tetiklenir. Her kural bağımsız bir Spring Bean olarak kayıtlıdır; `RuleEngineService` uygun fazın kurallarını çalıştırır ve `rule_violations` tablosuna yazar.

### Denetim Kaydı (AOP)
`@Auditable(actionType, targetEntity)` anotasyonu ile işaretlenen metodlar, Spring AOP interceptor tarafından yakalanarak `audit_logs` tablosuna kaydedilir. Controller metoduna ek kod yazmak gerekmez.

### Supervisor OTP Akışı
Supervisor'lar sisteme e-posta + OTP ile girer. OTP kodları `supervisor_access_codes` tablosunda TTL ile tutulur. Standart şifre akışı bu kullanıcı tipine uygulanmaz.

### Flyway Sıralı Migrasyon
Tüm şema değişiklikleri `V{n}__description.sql` formatında versiyonlanır. `ddl-auto: validate` üretimde Flyway'in şemayı yönettiğini güvence altına alır.

---

## Katkı

1. `main` dalından yeni bir feature branch oluştur:
   ```bash
   git checkout -b feature/açıklayıcı-isim
   ```
2. Değişikliklerini commit et ve GitLab'a push et.
3. `main` hedefli merge request aç.

---

> Proje Hacettepe Üniversitesi BBM384 stajı kapsamında geliştirilmektedir.
