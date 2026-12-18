# Hill Cipher: Penerapan Determinan dan Invers Matriks

Aplikasi desktop (Java Swing) untuk mengenkripsi dan mendekripsi pesan teks dengan **Hill Cipher**.
Project ini dibuat untuk menunjukkan penerapan Aljabar Linear, khususnya **determinan** dan **invers matriks**, pada bidang Teknik Informatika (kriptografi).

---

## 1. Latar Belakang

Keamanan informasi menjadi kebutuhan dasar di bidang Teknik Informatika. Pesan, data pengguna, dan dokumen yang dikirim lewat jaringan perlu disamarkan agar tidak bisa dibaca pihak yang tidak berhak. Proses menyamarkan pesan disebut **enkripsi**, dan mengembalikannya ke bentuk semula disebut **dekripsi**. Ilmu yang mempelajarinya adalah **kriptografi**.

Salah satu sandi klasik yang memanfaatkan aljabar linear secara langsung adalah **Hill Cipher**, diperkenalkan oleh Lester S. Hill pada tahun 1929. Pada sandi ini, pesan dipecah menjadi blok huruf, setiap blok diubah menjadi vektor angka, lalu **dikalikan dengan sebuah matriks kunci**. Hasil perkaliannya menjadi blok sandi (ciphertext).

Di sinilah konsep dari mata kuliah Aljabar Linear dipakai:

- **Perkalian matriks dan vektor** dipakai untuk proses enkripsi.
- **Determinan** dipakai untuk memeriksa apakah sebuah matriks kunci boleh dipakai. Kunci hanya valid jika determinannya relatif prima dengan 26 (jumlah huruf alfabet).
- **Invers matriks** dipakai untuk membuat kunci dekripsi, yaitu matriks yang "membatalkan" efek perkalian saat enkripsi.

Tanpa determinan dan invers, pesan yang sudah dienkripsi tidak bisa dikembalikan. Karena itu Hill Cipher cocok sebagai contoh nyata bahwa konsep yang sering dipelajari hanya sebagai latihan hitung ternyata punya kegunaan langsung di informatika.

Catatan: Hill Cipher adalah sandi klasik untuk pembelajaran. Karena sifatnya linear, sandi ini rentan jika sebagian pesan asli diketahui penyerang (*known-plaintext attack*), sehingga tidak dipakai untuk mengamankan data di dunia nyata. Namun gagasan dasarnya, yaitu mengacak data dengan operasi matriks, menjadi fondasi bagi sandi blok modern.

**Tujuan project:** membuat aplikasi yang tidak hanya menghasilkan hasil enkripsi dan dekripsi, tetapi juga **menampilkan langkah pengerjaan aljabar linear-nya** (minor, kofaktor, determinan, adjoin, invers, dan verifikasi), sehingga proses hitungnya bisa dipelajari.

---

## 2. Cara Menjalankan

### Prasyarat
- JDK 8 atau lebih baru
- Apache NetBeans (sudah membawa Maven sendiri). Koneksi internet dibutuhkan saat pertama kali membuka project agar Maven dapat mengunduh plugin yang diperlukan.

### Menjalankan di Apache NetBeans
1. Ekstrak file zip sampai menjadi folder biasa.
2. Buka NetBeans, pilih **File > Open Project**, lalu pilih folder `HillCipherMaven` (ikon project berlogo "m").
3. Klik kanan project, pilih **Run** (atau tekan **F6**). Main class `hillcipher.Main` sudah diatur di `pom.xml`.

### Cara memakai aplikasi
1. Pilih **ukuran kunci** (2 x 2 atau 3 x 3). Klik **Isi contoh kunci** untuk memakai kunci contoh, atau isi sendiri matriks kunci K dengan bilangan bulat (nilainya dihitung modulo 26).
2. Klik **Hitung det(K) dan K^-1** untuk melihat determinan, status kunci (valid atau tidak), matriks invers, dan langkah pengerjaannya.
3. Ketik pesan di kolom **Teks masukan**, lalu klik **Enkripsi**. Hasilnya muncul di kolom **Hasil**.
4. Klik **Hasil jadi masukan**, lalu **Dekripsi** untuk mengembalikan pesan ke bentuk semula.
5. Panel **Langkah pengerjaan** menampilkan seluruh perhitungan (dapat disembunyikan lewat kotak centang **Tampilkan langkah**).

Aturan program:
- Huruf A sampai Z bernilai 0 sampai 25. Huruf kecil diubah menjadi huruf besar, sedangkan angka, spasi, dan tanda baca dibuang.
- Jika panjang teks bukan kelipatan ukuran kunci, ditambahkan huruf `X` di akhir.
- Jika kunci tidak valid, program menolak dan menjelaskan alasannya.

### Contoh uji

| Kunci K | Plaintext | Ciphertext |
|---|---|---|
| `[3 3; 2 5]` | HELP | HIAT |
| `[6 24 1; 13 16 10; 20 17 15]` | ACT | POH |

---

## 3. Bagian Kode yang Menerapkan Aljabar Linear

### Arsitektur singkat

```
Main  ->  HillCipherGUI  ->  HillCipher
(titik masuk)  (tampilan & input)  (seluruh perhitungan aljabar linear)
```

### Letak implementasi (file `HillCipher.java`)

| Konsep | Method | Baris |
|---|---|---|
| **Determinan** (2 x 2 dengan ad - bc, n x n dengan ekspansi kofaktor baris pertama) | `determinan()` | 45 - 58 |
| Minor dan kofaktor | `matriksMinor()`, `minor()`, `kofaktor()`, `matriksKofaktor()` | 25, 60, 64, 69 |
| **Adjoin** (transpose matriks kofaktor) | `adjoin()` | 80 - 82 |
| Invers determinan modulo 26 | `inversModulo()` | 99 - 107 |
| **Invers matriks modulo 26** (versi ringkas) | `inversMatriksMod()` | 109 - 125 |
| Syarat kunci valid, gcd(det(K) mod 26, 26) = 1 | `analisisKunci()` (pemeriksaan di baris 210 - 223) dan `gcd()` | 154 - 271, 88 - 97 |
| Invers matriks + langkahnya (dipakai aplikasi saat dekripsi) | `analisisKunci()` (langkah 5 - 7 mulai baris 228) | 154 - 271 |
| Verifikasi K x K^-1 = I | `kaliMentah()` dan `analisisKunci()` (langkah 8 mulai baris 262) | 139 - 152 |
| **Perkalian matriks dengan vektor blok** (inti enkripsi dan dekripsi) | `prosesBlok()` (baris 350: `s += m[i][j] * v[j]`) | 310 - 381 |
| Enkripsi, C = K x P (mod 26) | `enkripsi()` | 284 - 298 |
| Dekripsi, P = K^-1 x C (mod 26) | `dekripsi()` | 300 - 308 |