# 🚀 IWMS (Internship Web Management System) Teknik Dokümantasyonu

## 📋 İçindekiler

1. [Proje Genel Bakış](#proje-genel-bakış)
2. [Sistem Mimarisi](#sistem-mimarisi)
3. [Teknoloji Stack'i](#teknoloji-stacki)
4. [Proje Yapısı](#proje-yapısı)
5. [Backend Katmanları](#backend-katmanları)
6. [Frontend Yapısı](#frontend-yapısı)
7. [Veritabanı Şeması](#veritabanı-şeması)
8. [API Endpoints](#api-endpoints)
9. [Güvenlik ve Kimlik Doğrulama](#güvenlik-ve-kimlik-doğrulama)
10. [Geliştirme Ortamı Kurulumu](#geliştirme-ortamı-kurulumu)
11. [Test Stratejisi](#test-stratejisi)
12. [Deployment](#deployment)

---

## 🎯 Proje Genel Bakış

**IWMS (Internship Web Management System)**, üniversite öğrencilerinin staj süreçlerini yönetmek için geliştirilmiş kapsamlı bir web uygulamasıdır. Sistem, öğrenciler, koordinatörler, danışmanlar ve yöneticiler için farklı roller ve yetkiler sunarak staj başvurularının, belgelerinin ve değerlendirmelerinin merkezi bir platformdan yönetilmesini sağlar.

### Temel Özellikler
- 🔐 Çok rollü kullanıcı yönetimi (Öğrenci, Koordinatör, Danışman, Admin)
- 📝 Staj başvuru ve onay süreçleri
- 📄 Belge yükleme ve yönetimi
- 📢 Staj ilanları ve duyurular
- 📊 Kural motoru ile otomatik değerlendirme
- 📧 E-posta bildirimleri
- 📋 Toplu öğrenci kayıt sistemi

---

## 🏗️ Sistem Mimarisi

```
┌─────────────────────────────────────────────────────────┐
│                     Frontend (React)                      │
│                    ├── Components                         │
│                    ├── Services                           │
│                    └── State Management                   │
└─────────────────┬───────────────────────────────────────┘
                  │ REST API
┌─────────────────▼───────────────────────────────────────┐
│                  Backend (Spring Boot)                    │
│         ├── Controllers                                   │
│         ├── Services                                      │
│         ├── Repositories                                  │
│         └── Security Layer                                │
└─────────────────┬───────────────────────────────────────┘
                  │ JPA/Hibernate
┌─────────────────▼───────────────────────────────────────┐
│                 Database (PostgreSQL)                     │
│              ├── Users & Roles                           │
│              ├── Internships                             │
│              └── Documents                               │
└─────────────────────────────────────────────────────────┘
```

---

## 💻 Teknoloji Stack'i

### Backend
- **Framework:** Spring Boot 3.5.11
- **Dil:** Java 21
- **Veritabanı:** PostgreSQL
- **ORM:** Hibernate/JPA
- **Migration:** Flyway
- **Güvenlik:** Spring Security + JWT
- **API Dokümantasyonu:** SpringDoc OpenAPI (Swagger)
- **Build Tool:** Maven
- **Mail Service:** Spring Mail
- **Excel İşlemleri:** Apache POI

### Frontend
- **Framework:** React 19.2.0
- **Build Tool:** Vite
- **Dil:** TypeScript
- **State Management:** React Query (TanStack Query)
- **Routing:** React Router Dom v7
- **Form Yönetimi:** React Hook Form + Zod
- **Stil:** Tailwind CSS
- **Çoklu Dil:** i18next
- **UI İkonları:** Lucide React

### DevOps & Altyapı
- **Containerization:** Docker & Docker Compose
- **Versiyon Kontrolü:** Git

---

## 📁 Proje Yapısı

```
pluribus/
├── apps/
│   ├── api/
│   │   └── iwms/                    # Backend uygulaması
│   │       ├── src/
│   │       │   ├── main/
│   │       │   │   ├── java/com/pluribus/iwms/
│   │       │   │   │   ├── auth/           # Kimlik doğrulama modülü
│   │       │   │   │   ├── common/         # Ortak yapılar
│   │       │   │   │   ├── coordinator/    # Koordinatör işlemleri
│   │       │   │   │   ├── faq/            # SSS modülü
│   │       │   │   │   ├── internship/     # Staj yönetimi
│   │       │   │   │   ├── internshipannouncement/ # Staj ilanları
│   │       │   │   │   ├── notification/   # Bildirim sistemi
│   │       │   │   │   ├── rules/          # Kural motoru
│   │       │   │   │   └── student/        # Öğrenci işlemleri
│   │       │   │   └── resources/
│   │       │   │       ├── application.yml
│   │       │   │       └── db/migration/   # Flyway migrations
│   │       │   └── test/                   # Test dosyaları
│   │       ├── pom.xml
│   │       └── Dockerfile
│   │
│   └── web/                          # Frontend uygulaması
│       ├── src/
│       │   ├── app/                 # Uygulama core yapıları
│       │   ├── components/          # Yeniden kullanılabilir bileşenler
│       │   ├── design-system/       # UI bileşen kütüphanesi
│       │   ├── features/            # Özellik bazlı modüller
│       │   ├── i18n/                # Çoklu dil desteği
│       │   ├── layouts/             # Sayfa düzenleri
│       │   ├── pages/               # Sayfa bileşenleri
│       │   ├── services/            # API servisleri
│       │   └── types/               # TypeScript tipleri
│       ├── package.json
│       └── Dockerfile
│
├── infra/                            # Altyapı konfigürasyonları
├── tasks/                            # Görev betikleri
└── docker-compose.yml               # Docker Compose yapılandırması
```

---

## 🎭 Backend Katmanları

### 1. Controller Katmanı
API endpoint'lerini tanımlar ve HTTP isteklerini karşılar.

**Modüller:**
- `AuthController` - Kimlik doğrulama işlemleri
- `StudentInternshipApplicationController` - Staj başvuruları
- `InternshipAnnouncementController` - Staj ilanları
- `FaqController` - SSS yönetimi
- `StudentNotificationController` - Bildirimler
- `RuleConfigController` - Kural motoru konfigürasyonu
- `StudentImportController` - Toplu öğrenci kaydı

### 2. Service Katmanı
İş mantığını içerir ve transaction yönetimini sağlar.

**Temel Servisler:**
- `AuthService` - Kullanıcı kimlik doğrulama
- `EmailService` - E-posta gönderimi
- `StudentInternshipApplicationService` - Staj başvuru süreçleri
- `InternshipAnnouncementService` - İlan yönetimi
- `RuleEngineService` - Kural değerlendirme
- `StudentImportService` - Excel ile toplu öğrenci kaydı

### 3. Repository Katmanı
Veritabanı işlemlerini gerçekleştirir (JPA/Hibernate).

### 4. Domain/Entity Katmanı
Veritabanı tablolarını temsil eden JPA entity'leri.

**Ana Entity'ler:**
- `User` - Kullanıcı bilgileri
- `Role` - Kullanıcı rolleri
- `Internship` - Staj kayıtları
- `InternshipDocument` - Staj belgeleri
- `InternshipAnnouncement` - Staj ilanları
- `StudentNotification` - Öğrenci bildirimleri
- `Faq` - SSS kayıtları
- `RuleConfig` - Kural tanımları

### 5. Security Katmanı
- **JWT Token Yönetimi:** `JwtTokenProvider`, `JwtAuthFilter`
- **Rol Bazlı Yetkilendirme:** STUDENT, COORDINATOR, SUPERVISOR, ADMIN, TA
- **CORS Yapılandırması:** Cross-origin isteklere izin

---

## ⚛️ Frontend Yapısı

### Sayfa Organizasyonu

**Kimlik Doğrulama:**
- `LoginPage` - Giriş sayfası
- `RegisterPage` - Kayıt sayfası
- `ForgotPasswordPage` - Şifre sıfırlama
- `SetPasswordPage` - Yeni şifre belirleme
- `SSOLoginPage` - Tek oturum açma

**Dashboard'lar (Rol Bazlı):**
- `StudentDashboardPage` - Öğrenci ana sayfası
- `CoordinatorDashboardPage` - Koordinatör paneli
- `AdminDashboardPage` - Yönetici paneli
- `SupervisorDashboardPage` - Danışman paneli
- `TADashboardPage` - Asistan paneli

**Öğrenci İşlemleri:**
- `StudentInternshipCourseSelectionPage` - Ders seçimi
- `StudentInternshipReportUploadPage` - Rapor yükleme
- `StudentInternshipReviewPage` - Başvuru inceleme
- `AdvertisementsPage` - İlan görüntüleme
- `StudentFaqPage` - SSS

**Yönetim Sayfaları:**
- `AdminAnnouncementsPage` - İlan yönetimi
- `AdminFaqListPage` - SSS listesi
- `AdminStudentImportPage` - Toplu öğrenci kaydı
- `CoordinatorManagementPage` - Koordinatör yönetimi

### State Management
- **React Query:** API çağrıları ve cache yönetimi
- **React Hook Form:** Form state yönetimi
- **Context API:** Global state (auth, theme)

### API Servisleri
```typescript
services/
├── api/           # Axios instance ve interceptors
├── auth/          # Kimlik doğrulama servisleri
├── internship/    # Staj işlemleri
├── notification/  # Bildirim servisleri
└── faq/           # SSS servisleri
```

---

## 🗄️ Veritabanı Şeması

### Temel Tablolar

**Kullanıcı Yönetimi:**
- `users` - Kullanıcı bilgileri
- `roles` - Sistem rolleri
- `user_roles` - Kullanıcı-rol ilişkileri
- `password_reset_tokens` - Şifre sıfırlama token'ları
- `blacklisted_tokens` - Geçersiz JWT token'ları

**Staj Yönetimi:**
- `internships` - Staj kayıtları
- `internship_documents` - Staj belgeleri
- `internship_announcements` - Staj ilanları
- `internship_announcement_applications` - İlan başvuruları

**Bildirim & İletişim:**
- `student_notifications` - Öğrenci bildirimleri
- `notification_dispatch_groups` - Bildirim grupları
- `faqs` - Sık sorulan sorular

**Kural Motoru:**
- `rule_configs` - Kural tanımları
- `rule_violations` - Kural ihlalleri
- `rule_evaluation_results` - Değerlendirme sonuçları

### Migration Stratejisi
Flyway kullanılarak versiyonlanmış migration dosyaları:
- `V1__init_core_identity.sql` - Temel kimlik tabloları
- `V2__seed_users.sql` - Başlangıç kullanıcıları
- `V3__add_profiles.sql` - Kullanıcı profilleri
- `V4__add__internship.sql` - Staj tabloları
- ... (Toplam 13 migration)

---

## 🔌 API Endpoints

### Authentication
```
POST   /api/auth/login                 # Giriş
POST   /api/auth/register              # Kayıt
POST   /api/auth/logout                # Çıkış
POST   /api/auth/forgot-password       # Şifre sıfırlama
POST   /api/auth/set-password          # Şifre belirleme
POST   /api/auth/supervisor/login      # Danışman girişi
POST   /api/auth/supervisor/verify-otp # OTP doğrulama
```

### Internship Management
```
GET    /api/internships                      # Staj listesi
POST   /api/internships                      # Yeni staj
GET    /api/internships/{id}                 # Staj detayı
PUT    /api/internships/{id}                 # Staj güncelleme
POST   /api/internships/{id}/documents       # Belge yükleme
POST   /api/internships/{id}/submit          # Başvuru gönderme
```

### Announcements
```
GET    /api/announcements                    # İlan listesi
POST   /api/announcements                    # Yeni ilan (Admin)
GET    /api/announcements/{id}               # İlan detayı
PUT    /api/announcements/{id}               # İlan güncelleme
DELETE /api/announcements/{id}               # İlan silme
```

### FAQ Management
```
GET    /api/faqs                            # SSS listesi
POST   /api/faqs                            # Yeni SSS (Admin)
PUT    /api/faqs/{id}                       # SSS güncelleme
DELETE /api/faqs/{id}                       # SSS silme
```

### Notifications
```
GET    /api/notifications                   # Bildirim listesi
POST   /api/notifications                   # Yeni bildirim
PUT    /api/notifications/{id}/read         # Okundu işaretle
DELETE /api/notifications/{id}              # Bildirim silme
```

### Student Import
```
POST   /api/coordinator/import/students     # Excel ile öğrenci kaydı
GET    /api/coordinator/import/template     # Şablon indirme
```

### Rule Engine
```
GET    /api/rules/configs                   # Kural listesi
POST   /api/rules/configs                   # Yeni kural
PUT    /api/rules/configs/{id}              # Kural güncelleme
POST   /api/rules/evaluate                  # Kural değerlendirme
```

---

## 🔐 Güvenlik ve Kimlik Doğrulama

### JWT Token Yapısı
- **Algoritma:** HS512
- **Token Süresi:** 24 saat (yapılandırılabilir)
- **Token İçeriği:** userId, email, roles, exp

### Güvenlik Önlemleri
1. **Şifre Politikası:** BCrypt ile hash'leme
2. **CORS Konfigürasyonu:** İzin verilen origin'ler tanımlı
3. **Rate Limiting:** API endpoint koruması
4. **Token Blacklisting:** Logout sonrası token geçersizleştirme
5. **Rol Bazlı Erişim Kontrolü (RBAC)**
6. **XSS ve CSRF Koruması**

### Roller ve Yetkiler
```
ADMIN:        Tam yetki
COORDINATOR:  Öğrenci ve staj yönetimi
SUPERVISOR:   Danışmanlık işlemleri
STUDENT:      Kendi staj işlemleri
TA:           Asistan yetkileri
```

---

## 🛠️ Geliştirme Ortamı Kurulumu

### Önkoşullar
- Java 21
- Node.js 18+
- PostgreSQL 16
- Docker & Docker Compose
- Maven
- Git

### Backend Kurulum

1. **Veritabanı Yapılandırması**
```bash
# .env dosyası oluştur
cp apps/api/iwms/.env.example apps/api/iwms/.env
# Veritabanı bilgilerini düzenle
```

2. **Maven Bağımlılıklarını Yükle**
```bash
cd apps/api/iwms
./mvnw clean install
```

3. **Uygulamayı Başlat**
```bash
./mvnw spring-boot:run
```

### Frontend Kurulum

1. **Bağımlılıkları Yükle**
```bash
cd apps/web
npm install
```

2. **Development Server**
```bash
npm run dev
```

### Docker ile Kurulum

```bash
# Tüm servisleri başlat
docker-compose up -d

# Logları takip et
docker-compose logs -f

# Servisleri durdur
docker-compose down
```

### Ortam Değişkenleri (.env)
```env
# Database
POSTGRES_DB=iwms
POSTGRES_USER=iwms_user
POSTGRES_PASSWORD=your_password
POSTGRES_PORT=5432

# JWT
JWT_SECRET=your_jwt_secret
JWT_EXPIRATION_MS=86400000

# Mail Service
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email
MAIL_PASSWORD=your_password

# Application
APP_BASE_URL=http://localhost:8080
APP_FRONTEND_URL=http://localhost:5173
APP_DEV_MODE=true
```

---

## 🧪 Test Stratejisi

### Backend Testleri

**Test Türleri:**
- **Unit Tests:** Service ve utility sınıfları
- **Integration Tests:** Repository ve controller katmanları
- **Security Tests:** Yetkilendirme kontrolleri

**Test Araçları:**
- JUnit 5
- Mockito
- Spring Boot Test
- H2 (Test veritabanı)

**Test Organizasyonu:**
```
src/test/java/com/pluribus/iwms/
├── auth/
│   ├── integration/
│   │   ├── controller/
│   │   └── repository/
│   └── services/
├── coordinator/
│   ├── controller/
│   └── service/
├── faq/
│   ├── controller/
│   ├── integration/
│   └── service/
└── notification/
    ├── integration/
    └── service/
```

**Test Çalıştırma:**
```bash
# Tüm testleri çalıştır
./mvnw test

# Belirli bir test sınıfı
./mvnw test -Dtest=AuthServiceTest

# Integration testleri
./mvnw test -Dtest=*IntegrationTest
```

### Frontend Testleri

**Test Komutları:**
```bash
# Linting
npm run lint

# Type checking
npm run build
```

---

## 🚀 Deployment

### Production Build

**Backend:**
```bash
cd apps/api/iwms
./mvnw clean package
# target/iwms-0.0.1-SNAPSHOT.jar oluşturulur
```

**Frontend:**
```bash
cd apps/web
npm run build
# dist/ klasörü oluşturulur
```

### Docker Images

**Backend Dockerfile:**
```dockerfile
FROM openjdk:21-jdk-slim
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

**Frontend Dockerfile:**
```dockerfile
FROM node:18-alpine AS build
WORKDIR /app
COPY . .
RUN npm ci && npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
```

### Production Konfigürasyonu

1. **SSL/TLS Sertifikaları**
2. **Reverse Proxy (Nginx)**
3. **Load Balancer**
4. **Database Backup Stratejisi**
5. **Monitoring ve Logging**
6. **CI/CD Pipeline**

### Monitoring ve Logging
- **Health Check:** `/actuator/health`
- **Metrics:** Spring Boot Actuator
- **Logs:** SLF4J + Logback
- **Application Monitoring:** Prometheus + Grafana önerilir

---

## 📚 Ek Kaynaklar

### API Dokümantasyonu
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI Spec: `http://localhost:8080/v3/api-docs`

### Varsayılan Kullanıcılar (Development)
```
Admin:       admin@hacettepe.edu.tr / admin123
Coordinator: coordinator@hacettepe.edu.tr / coordinator123
Student:     student@hacettepe.edu.tr / student123
Supervisor:  supervisor@hacettepe.edu.tr / supervisor123
```

### Sorun Giderme

**Veritabanı Bağlantı Hatası:**
- PostgreSQL servisinin çalıştığını kontrol et
- `.env` dosyasındaki credentials'ları doğrula

**CORS Hatası:**
- `CorsConfig.java` dosyasında allowed origins'i kontrol et
- Frontend URL'inin doğru tanımlandığından emin ol

**JWT Token Hatası:**
- Token süresinin dolmadığını kontrol et
- JWT_SECRET'in backend ve frontend'de aynı olduğundan emin ol

---

## 🤝 Katkıda Bulunma

1. Repository'yi fork et
2. Feature branch oluştur (`git checkout -b feature/amazing-feature`)
3. Değişikliklerini commit et (`git commit -m 'Add amazing feature'`)
4. Branch'e push et (`git push origin feature/amazing-feature`)
5. Pull Request oluştur

### Kod Standartları
- **Java:** Google Java Style Guide
- **TypeScript:** ESLint + Prettier konfigürasyonu
- **Git Commits:** Conventional Commits
- **API:** RESTful best practices

---

## 📝 Lisans

Bu proje Hacettepe Üniversitesi BBM384 dersi kapsamında geliştirilmiştir.

---

## 👥 İletişim

Sorularınız için proje ekibiyle iletişime geçebilirsiniz.

**Proje Deposu:** [GitHub/GitLab URL]

---

*Bu dokümantasyon, IWMS projesinin v0.0.1-SNAPSHOT versiyonu için hazırlanmıştır.*