## 1. Proje Hedefi

Bu proje, küçük bir derneğin üye kayıt, üyelik durumu ve aidat takibini yapabileceği bir **bilgi sistemi** oluşturmayı hedefler.  
Backend tarafında **Java Spring Boot** kullanılarak **Clean Architecture** yaklaşımıyla geliştirilecektir.

---

## 2. Temel Veri Modelleri

Sistemde üç ana veri modeli vardır:

### 2.1 Üye Bilgileri (`Member`)
- `memberId` : UUID / Integer (Primary Key)  
- `firstName` : Ad  
- `lastName` : Soyad  
- `nationalId` : T.C. Kimlik No  
- `nationality` : Tabiiyeti  
- `fatherName` : Baba Adı  
- `motherName` : Anne Adı  
- `gender` : Cinsiyet  
- `occupation` : Meslek  
- `email` : E-mail  
- `address` : Yerleşim Yeri  
- `photoUrl` : Fotoğraf (dosya yolu)

### 2.2 Üyelik Durumu (`MembershipStatus`)
- `membershipId` : UUID / Integer (Primary Key)  
- `memberId` : Foreign Key → `Member`  
- `startDate` : Üyeliğe giriş tarihi  
- `endDate` : Üyelikten çıkış tarihi (opsiyonel)  
- `notes` : Açıklamalar

### 2.3 Aidat Kayıtları (`Dues`)
- `dueId` : UUID / Integer (Primary Key)  
- `memberId` : Foreign Key → `Member`  
- `year` : Yıl  
- `receiptDate` : Alındı belgesi tarihi  
- `sequenceNo` : Sıra No  
- `amount` : Miktar

---

## 3. Clean Architecture Katmanları

Backend, **Clean Architecture** prensibine göre aşağıdaki katmanlara ayrılır:

1. **Entities (Domain Layer)**
   - Temel iş modelleri (`Member`, `MembershipStatus`, `Dues`)  
   - İş kuralları ve domain mantığı burada tutulur.

2. **Use Cases (Application Layer)**
   - İş mantığını uygular (ör. üyelik başlatma, aidat kaydı ekleme)  
   - Bu katman, veri kaynağı veya UI’den bağımsızdır.

3. **Interface / Adapters (Interface Layer)**
   - REST API controller’ları  
   - DTO ve request-response mapping  
   - Servisleri use case’lere bağlar

4. **Infrastructure (Infrastructure Layer)**
   - PostgreSQL veri erişim katmanı (Repository Pattern)  
   - Dosya sistemi / fotoğraf yönetimi  
   - Email / logging gibi dış servisler

---

## 4. API / İş Akışı Önerisi

| İşlem | Endpoint | Açıklama |
|-------|---------|----------|
| Üye ekle | POST /members | Yeni üye kaydı |
| Üye bilgisi güncelle | PUT /members/{id} | Mevcut üye bilgisi güncelle |
| Üye bilgisi getir | GET /members/{id} | Üye detayları |
| Tüm üyeler | GET /members | Listeleme |
| Üyelik durumu ekle | POST /members/{id}/membership | Üyelik başlatma veya güncelleme |
| Aidat kaydı ekle | POST /members/{id}/dues | Yeni aidat kaydı |
| Aidat listesi | GET /members/{id}/dues | Üyenin aidat kayıtları |

> Bu API tasarımı, Clean Architecture prensibine uygun olacak şekilde **controller → use case → repository → DB** akışını takip eder.

---

## 5. Algoritma / İş Akışı

### 5.1 Üye Kaydı

1. Frontend’den üye bilgileri POST edilir  
2. Controller → Use Case çağırır → validation yapılır  
3. Repository → PostgreSQL’e kayıt eklenir  
4. Başarılı işlem → response döner

### 5.2 Üyelik Başlatma

1. Frontend’den `startDate` bilgisi gelir  
2. Controller → Use Case → domain mantığı kontrol eder (ör. aynı üye için aktif üyelik var mı)  
3. Repository → yeni membership status kaydı eklenir

### 5.3 Aidat Kaydı

1. Frontend’den aidat bilgileri gelir (year, amount, receiptDate)  
2. Use Case → ilgili üye kontrol edilir, aidat kaydı eklenir  
3. Response → başarılı / hata mesajı döner

---

## 6. Genel Yol Haritası (Backend Odaklı)

1. **Veritabanı Tasarımı**  
   - `Member`, `MembershipStatus`, `Dues` tablolarını oluştur  
   - İlişkileri ve primary/foreign key’leri belirle  

2. **Domain Layer**  
   - `Member`, `MembershipStatus`, `Dues` entity class’ları oluştur  
   - Temel iş kuralları ve validasyonlar ekle  

3. **Use Case Layer**  
   - CRUD işlemleri için use case sınıfları  
   - İş kuralları (ör. aynı yıl için aidat tekrar eklenmesin)  

4. **Repository / Infrastructure Layer**  
   - PostgreSQL bağlantısı, JPA veya JDBC kullan  
   - Fotoğraf yönetimi (dosya sistemi veya path)  

5. **Interface Layer (API)**  
   - Spring Boot controller’ları oluştur  
   - JSON request / response mapping  
   - Swagger ile API dokümantasyonu  

6. **Test & Validation**  
   - Unit test → domain ve use case layer  
   - Integration test → controller → use case → repository  

7. **Frontend ile Entegrasyon** (İlerleyen adım)  
   - API endpoint’lerini test et  
   - React frontend ile çağrılar yapılabilir

---

## 7. Notlar / Öneriler

- Backend önce lokal geliştirilip test edilsin, VPS ve domain sonraya bırakılabilir.  
- Clean Architecture sayesinde, ileride backend değişse bile frontend ve DB bağımsız kalır.  
- Validation, logging ve exception handling mutlaka katman bazında yapılmalı.  
- Fotoğraflar veritabanında saklanmasın, sadece dosya yolu DB’de tutulmalı.  

---

## 8. Özet

- **Backend öncelikli**: Domain → Use Case → Repository → Controller  
- **Clean Architecture ile ayrıştırılmış katmanlar**  
- **Veri modeli**: `Member`, `MembershipStatus`, `Dues`  
- **Algoritmik iş akışları** hazırlanmış  
- **Frontend ve deployment** sonraki adım olarak planlandı