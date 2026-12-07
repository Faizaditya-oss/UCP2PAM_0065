# Progress UCP-2 PAM 2026: TernakKU

## Info Tugas
- Repo: UCP2PAM_0065 (Public)
- Branch `backend` = RESTful API Node.js/Express + MySQL (sumber: github.com/PascalPPshaa/ternak-be)
- Branch `main` = Aplikasi Kotlin (MVVM + Navigation Compose + Retrofit), min. 15 commit
- Fitur: Login JWT (authentication + authorization via middleware), CRUDS katalog hewan
- Deadline: sesuai kelas (3-9 Des atau 4-10 Des 2026, 21:00 WIB)
- Wajib: dokumen Word berisi semua prompt AI, dikumpulkan di MyKlass
- Presentasi: 5 menit demo + 15 menit tanya jawab, project harus sudah running

## Struktur Folder Lokal
- D:\backend  -> branch backend
- D:\mobile   -> branch main (belum dibuat)

## Status
- [x] Clone ternak-be ke D:\backend, hapus .git bawaan
- [x] npm install
- [x] Remote diarahkan ke repo sendiri, branch backend ter-push
- [x] Cek .env tidak ikut ter-push
- [x] Backend running + DB MySQL siap
- [x] Tes login & CRUDS di Postman
- [x] Catat kontrak API (base URL, endpoint, JSON, field model)
- [ ] Buat project Android di D:\mobile, branch main
- [ ] Mobile: 15 commit (init, dependencies, model, API service,
      Retrofit client, token storage, repository, ViewModel auth,
      UI login, navigation, ViewModel katalog, UI list+search,
      UI tambah/edit, hapus+detail, polish)
- [ ] Set default branch GitHub ke main
- [ ] Susun dokumen Word prompt AI, upload ke MyKlass
- [ ] Latihan demo 5 menit + pahami alur JWT, middleware, MVVM, interceptor

## Catatan Teknis
- Emulator Android: base URL http://10.0.2.2:PORT/, aktifkan usesCleartextTraffic
- Header token: Authorization: Bearer <token>
- PowerShell hapus .git: Remove-Item -Recurse -Force .git


## Status Test Postman API
HASIL =
- POST http://localhost:3000/api/v1/auth/register (200 OK).
  <img width="1591" height="998" alt="image" src="https://github.com/user-attachments/assets/7e07ecd2-b790-4819-ba4e-439826a6539e" />

- POST http://localhost:3000/api/v1/auth/login (200 OK) → Menghaslkan Bearer Token.
 <img width="1587" height="996" alt="Screenshot 2026-12-07 175554" src="https://github.com/user-attachments/assets/ea8c5253-e28c-4f04-aa68-ac6b6cf6a74d" />


- POST http://localhost:3000/api/v1/hewan (201 Created) → Data berhasil ditambahkan.
  <img width="1588" height="993" alt="image" src="https://github.com/user-attachments/assets/081bece2-49f9-4d3a-ab81-f0affa1ff00a" />

- PUT http://localhost:3000/api/v1/hewan/1 (200 OK) → Update Berhasil.
  <img width="1593" height="991" alt="image" src="https://github.com/user-attachments/assets/f4db909e-73ba-432b-8dcb-6bb1a80f89fb" />

- GET http://localhost:3000/api/v1/hewan/1 (200 OK) → Data berhasil diambil.
  <img width="1587" height="992" alt="image" src="https://github.com/user-attachments/assets/376e5432-bcee-4da1-82a1-fd5a2364930a" />

- DELETE http://localhost:3000/api/v1/hewan/1 (200 OK) → Data hewan berhasil di hapus.
  <img width="1587" height="997" alt="image" src="https://github.com/user-attachments/assets/40af0987-2b55-47da-9b17-0b2763de6fc2" />

- GET http://localhost:3000/api/v1/hewan/1 → Tidak di temukan karena di hapus.
  <img width="1592" height="992" alt="image" src="https://github.com/user-attachments/assets/ec9a0dde-9a21-463b-bbd5-14ec51905125" />
