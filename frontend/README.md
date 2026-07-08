# Dernek Üye Kayıt – Frontend

Backend API'yi test etmek için React (Vite) arayüzü.

## Gereksinimler

- Node.js 18+
- Backend çalışır durumda olmalı: `http://localhost:8085`

## Çalıştırma

```bash
cd frontend
npm install
npm run dev
```

Tarayıcıda **http://localhost:5173** açılır. Vite, `/api` isteklerini otomatik olarak `http://localhost:8085` adresine yönlendirir.

## Giriş

Varsayılan kullanıcı (backend ilk açılışta oluşturur): **admin** / **admin**

## Sayfalar

- **Giriş** – Kullanıcı adı ve şifre ile JWT alınır.
- **Üyeler** – Liste, yeni üye, detay/düzenle.
- **Üye detay** – Kimlik/adres, üyelik kayıtları (ekleme), aidat kayıtları (ekleme).
