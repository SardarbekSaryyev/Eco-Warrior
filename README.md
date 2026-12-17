# Eco Warrior - Tugas Masa Depan DPBO

## Janji

Saya Sardarbek Saryyev dengan NIM 2521823 mengerjakan Tugas Masa Depan pada Mata Kuliah Desain dan Pemrograman Berorientasi Objek (DPBO) untuk keberkahan-Nya maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.

## Struktur File

```
EcoWarrior/
├── src/
│   ├── Main.java
│   ├── contract/      MenuContract.java, GameContract.java
│   ├── model/         Entity, Bunker, EcoWarrior, Destroyer, Fire, Bullet, Particle,
│   │                  FloatingText, Scorch, GameState, Achievement, AchievementModel, Database
│   ├── presenter/     MenuPresenter, GamePresenter, GameLoop
│   ├── view/          MainFrame, MenuView, GameView, GameViewSize, Art, Scenery, Draw,
│   │                  FancyButton, Sprites
│   └── sound/         SoundManager, Mixer, WavLoader
├── assets/            gambar (png/jpg) dan CREDITS.txt
├── lib/               mysql-connector-j (jar, diunduh sendiri)
├── docs/              Diagram.drawio, Diagram.mmd
├── database.sql
├── run.sh
└── README.md
```

## Cara Menjalankan

1. Jalankan MySQL (MAMP). Pengaturan bawaan program: host `localhost`, port `8889`, user `root`, password `root`. Jika berbeda, set variabel lingkungan `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASS`.
2. Unduh `mysql-connector-j-x.x.x.jar` dari Maven Central dan taruh di folder `lib/`.
3. Jalankan `bash run.sh` (kompilasi manual dengan `javac`, lalu `java`). Database `db_ecowarrior` dan tabel `tachievement` dibuat otomatis. File `database.sql` disediakan sebagai cadangan.

Kompilasi manual tanpa skrip:

```
javac -d out $(find src -name "*.java")
java -cp "out:lib/*" Main
```

## Diagram

File: `docs/Diagram.drawio` (2 halaman: class diagram model dan arsitektur MVP) dan `docs/Diagram.mmd` (Mermaid). Buka di diagrams.net lalu ekspor PNG tanpa transparent background.

Notasi: segitiga kosong = inheritance, belah ketupat penuh = composition, garis putus-putus berpanah = dependency, garis polos = association.

## Desain

Arsitektur yang dipakai adalah **MVP** (Model - View - Presenter). View tidak pernah mengakses Model atau database secara langsung. Semua komunikasi lewat Presenter, dan kontraknya ditulis di interface `MenuContract` dan `GameContract`.

Konsep OOP yang dipakai:

- Abstract class dan single inheritance: `Entity` menjadi induk `Bunker`, `EcoWarrior`, `Destroyer`, `Fire`, `Bullet` (hierarchical).
- Composition: `GameState` memiliki daftar `EcoWarrior`, `Destroyer`, `Fire`, `Bullet`, dan dua `Bunker`.
- Interface: `MenuContract` dan `GameContract` (View dan Presenter).
- Thread: `GameLoop implements Runnable` menjalankan animasi.
- Enkapsulasi: semua atribut `private`/`protected`, diakses lewat method.

### Penjelasan Class dan Alasan

| Class | Deskripsi dan alasan dibuat |
|---|---|
| `Entity` | Induk semua benda di arena. Posisi, ukuran, dan nyawa (`hp`) sama untuk semua, sehingga ditulis sekali di sini, bukan diulang di lima class. Dibuat abstract karena tidak ada benda "Entity" saja di game. |
| `Bunker` | Tempat keluar Eco Warrior dan Destroyer. `hp` bunker Eco Warrior dipakai sebagai syarat Game Over. |
| `EcoWarrior` | Pion pemadam. Punya `target` (destroyer atau api yang diklik), `home` (posisi menunggu), dan `cooldown` (jeda tembak). `cooldown` dipisah per pion supaya tiap pion menembak bergantian. |
| `Destroyer` | Pion perusak. Punya `goal` (tujuan jalan), dan `fireTimer` (hitung mundur membuat api). `hp` = 3 supaya perlu beberapa tembakan. |
| `Fire` | Titik api yang dibuat Destroyer. `hp` = 2. Dibuat class sendiri karena dihitung terpisah pada achievement. |
| `Bullet` | Tembakan air. Menyimpan `target` agar peluru mengejar sasaran dan hilang jika sasaran sudah mati. |
| `Particle` | Efek visual kecil (percikan air, asap, percikan api) yang bergerak dan hilang sendiri. Dibuat class sendiri karena jumlahnya banyak dan umurnya pendek, jadi tidak perlu `hp` seperti `Entity`. |
| `FloatingText` | Teks kecil yang naik dan memudar (+10, +5) saat destroyer jatuh atau api padam. Class sendiri karena hanya efek tampilan dengan umur pendek. |
| `Scorch` | Bekas hangus di tanah tempat api padam, memudar pelan-pelan. |
| `Sprites` | Memuat gambar dari folder `assets`. Jika gambar tidak ada, `GameView` memakai gambar buatan kode sehingga game tetap jalan. |
| `GameState` | Menyimpan seluruh isi satu permainan dan skor. Dipisah dari Presenter agar View hanya membaca data, dan Presenter hanya mengubah data. Skor: 10 per destroyer, 5 per api. |
| `Achievement` | Satu baris tabel `tachievement` (username, achievement, destroyer, fire). Dipakai View untuk menampilkan tabel. |
| `Database` | Hanya mengurus koneksi dan pembuatan tabel. Dipisah dari `AchievementModel` agar pengaturan koneksi ada di satu tempat. |
| `AchievementModel` | Semua query ke `tachievement`: ambil semua data, tambah user jika belum ada (dicek dulu dengan `SELECT COUNT(*)`, karena tabel tidak memakai primary key), ambil achievement, dan tambah hasil permainan (`UPDATE ... SET kolom = kolom + ?`) sehingga nilai terus bertambah tiap bermain. |
| `MenuContract`, `GameContract` | Kontrak View dan Presenter, sesuai pola MVP. |
| `MenuPresenter` | Validasi username (tidak kosong, maks. 50 karakter), memuat tabel, dan menyimpan username hanya saat tombol Play diklik. |
| `GamePresenter` | Proses bisnis game: spawn, pergerakan, tembakan, tabrakan, input mouse, input spasi, Game Over, dan simpan hasil. |
| `GameLoop` | `Runnable` yang memanggil `update()` sekitar 60 kali per detik. Dibuat sebagai thread agar animasi tidak membekukan GUI. |
| `MainFrame` | JFrame dengan `CardLayout` untuk berpindah menu dan game. |
| `MenuView` | Tampilan awal: tabel (ada scroll), kolom username, tombol Play, Quit, dan slider volume. |
| `GameView` | Menggambar arena, HUD, banner wave, layar Game Over, dan menerima klik mouse, spasi, serta tombol M (bisukan suara). |
| `Art`, `Scenery`, `Draw`, `FancyButton` | Kelas bantu gambar: karakter beranimasi, tiga jenis destroyer, api, bunker, tanah dan pohon (digambar sekali lalu disimpan sebagai gambar agar cepat), panel HUD, dan tombol. Dipisah dari `GameView` supaya `GameView` tidak terlalu panjang. |
| `SoundManager` | Bonus: musik menu, musik permainan, efek suara, volume, dan bisu. Dipegang oleh View karena suara adalah urusan tampilan/pengalaman, bukan aturan game. |
| `WavLoader`, `Mixer` | `WavLoader` membaca file `.wav` dari `assets/sounds/` menjadi data suara, lalu `Mixer` mencampurnya (musik berulang, efek, volume) dan mengirimnya ke `SourceDataLine`. Daftar file dan sumbernya ada di `assets/CREDITS.txt`. |
| `Main` | Menyusun semua class (Model, Presenter, View) lalu menampilkan `MainFrame`. |

## Alur dan Aturan Game

- Saat dijalankan, tampil semua isi tabel `tachievement` (ada scroll), kolom username, tombol Play dan Quit, serta slider volume.
- Username dimasukkan ke tabel hanya saat Play diklik dan belum ada. Jika sudah ada, hanya hasil permainan yang ditambahkan.
- Eco Warrior keluar dari bunker kanan bawah (hijau muda), Destroyer dari bunker kiri bawah (gelap). Keduanya dibuat otomatis. Eco Warrior mulai 3 dan bertambah sampai 6.
- Klik destroyer atau api: Eco Warrior terdekat yang sedang menganggur (jika semua sibuk, yang terdekat) berjalan ke sasaran lalu menembakkan air.
- Tiga jenis destroyer: biasa (HP 3, 10 poin), pelari (cepat, HP 2, 15 poin), brute (lambat, HP 6, 30 poin, merusak bunker 2). Api HP 2, 5 poin.
- Game berjalan per **wave** (tiap 1800 tick, sekitar 30 detik). Makin tinggi wave, destroyer makin banyak, makin cepat muncul, dan api makin sering.
- Destroyer berjalan, membuat api, dan sebagian menuju bunker Eco Warrior. Jika menabrak, HP bunker (5) berkurang.
- **Game Over:** HP bunker habis atau jumlah api yang menyala mencapai 14.
- **Spasi:** menghentikan permainan, hasil disimpan, langsung kembali ke tampilan awal (muncul ringkasan singkat).
- **M:** bisukan atau nyalakan suara.
- **Level:** setiap 500 achievement naik 1 level (maksimal 5), jeda tembak Eco Warrior makin cepat.
- **Bonus:** musik di menu dan di game, efek suara, slider volume.

## Asumsi

- MySQL berjalan di MAMP dengan port 8889, user `root`, password `root`.
- Satu permainan ditambahkan ke total: `destroyer`, `fire`, dan `achievement` (10/15/30 per destroyer sesuai jenis + 5 per api).
- Semua gambar digambar lewat kode (Java2D) dan semua suara dibuat lewat kode, jadi tidak ada aset luar. Gambar sendiri yang ditaruh di folder `assets` akan menggantikan gambar bawaan.

## Aset Gambar dan Kredit

Nama file gambar (png atau jpg) di folder `assets`: `background`, `menu_bg`, `ecowarrior`, `destroyer`, `fire`, `bunker_eco`, `bunker_destroyer`, `bullet`. Gambar karakter sebaiknya PNG dengan latar transparan.

Kredit aset (nama pembuat, sumber, lisensi) ditulis di `assets/CREDITS.txt` dan di bagian ini:

- Tidak ada aset luar: gambar dan suara dibuat lewat kode oleh pembuat. Jika menambahkan gambar sendiri, tulis di sini.

## Dokumentasi

(Tempel screenshot di sini.)
