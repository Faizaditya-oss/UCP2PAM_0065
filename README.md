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
- [ ] Catat kontrak API (base URL, endpoint, JSON, field model)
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
- POST http://localhost:3000/api/v1/auth/login (200 OK) → Menghaslkan Bearer Token.
- POST http://localhost:3000/api/v1/hewan (201 Created) → Data berhasil ditambahkan.
- PUT http://localhost:3000/api/v1/hewan/1 (200 OK) → Update Berhasil.
- GET http://localhost:3000/api/v1/hewan/1 (200 OK) → Data berhasil diambil.
- DELETE http://localhost:3000/api/v1/hewan/1 (200 OK) → Data hewan berhasil di hapus.
- GET http://localhost:3000/api/v1/hewan/1 → Tidak di temukan karena di hapus.