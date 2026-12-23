# Aplikasi CRUD Daftar Tugas — Java Thread & Database

Tugas **3B - Java Coding Practice - Thread and Database - 2026**

| | |
|---|---|
| **NIM** | F1D02510123 |
| **Nama** | Muhammad Ariq Nabhan |

## Deskripsi

Aplikasi desktop sederhana berbasis **Java Swing** untuk mengelola daftar tugas (to-do list)
dengan operasi **CRUD** ke database **MySQL**. Kode dibuat dengan pola **DAO (Data Access Object)**
dan proses database dijalankan di **thread terpisah** supaya tampilan (GUI) tidak *freeze*.

## Ketentuan Tugas dan Implementasinya

| No | Ketentuan dosen | Implementasi di kode |
|----|-----------------|----------------------|
| 1 | Database: pakai SQL connector.jar, copy ke folder project, import di *Referenced Libraries* (VS Code) | MySQL Connector/J di folder `lib/`, di-import lewat **JAVA PROJECTS > Referenced Libraries** |
| 2 | CRUD dengan DAO: connection, PreparedStatement, transaction, ResultSet | `dao/DatabaseConnection.java` (connection) dan `dao/TugasDAO.java` (PreparedStatement, transaction `commit`/`rollback`, ResultSet) |
| 3 | Pola: DB di thread > invokeLater > UI/GUI | Method `jalankanDiThread()` di `ui/MainFrame.java` |
| 4 | Klik handler > disable button > tampilkan label "Saving..." | Method `aturSibuk()` di `ui/MainFrame.java`, label status berubah menjadi **Saving...** |

## Fitur

- **Create** — menambah tugas baru
- **Read** — menampilkan semua tugas di tabel
- **Update** — mengubah nama tugas dan menandai tugas selesai
- **Delete** — menghapus tugas (dengan dialog konfirmasi)
- Tombol dinonaktifkan dan label status berubah (`Saving...`, `Deleting...`, `Loading...`) selama proses database berjalan

## Struktur Project

```
TodoCRUD/
├── src/
│   ├── Main.java                    # titik masuk program
│   ├── model/
│   │   └── Tugas.java               # model data (id, nama, selesai)
│   ├── dao/
│   │   ├── DatabaseConnection.java  # pengaturan koneksi JDBC
│   │   └── TugasDAO.java            # CRUD: PreparedStatement, transaction, ResultSet
│   └── ui/
│       └── MainFrame.java           # GUI, event listener, thread
├── lib/                             # taruh mysql-connector-j-x.x.x.jar di sini
├── screenshots/                     # screenshot hasil program
├── database.sql                     # script database MySQL
└── README.md
```

## Penjelasan Kode

### 1. DAO dan Transaction (`TugasDAO.java`)
- **Read** memakai `PreparedStatement` dan `ResultSet`, hasilnya diubah menjadi `List<Tugas>`.
- **Create / Update / Delete** memakai `PreparedStatement` di dalam **transaction**:

```java
conn.setAutoCommit(false);   // mulai transaksi
ps.executeUpdate();          // jalankan perintah
conn.commit();               // sukses -> simpan permanen
// jika SQLException -> conn.rollback() lalu exception dilempar kembali
```

- Parameter selalu diisi dengan tanda `?` (bukan digabung string) agar aman dari **SQL Injection**.
- Semua resource ditutup otomatis dengan `try-with-resources`.

### 2. Pola Thread (`MainFrame.java`)

```
Klik tombol (EDT)
   │  1. tombol di-disable, label = "Saving..."
   ▼
Thread "db-thread"  ──►  2. proses database lewat DAO
   │
   ▼
SwingUtilities.invokeLater  ──►  3. update tabel + label di EDT, tombol aktif kembali
```

- **EDT (Event Dispatch Thread)** adalah satu-satunya thread yang boleh mengubah komponen Swing.
- Proses database yang lambat dijalankan di thread lain agar GUI tetap responsif.
- Hasil dikembalikan ke GUI lewat `SwingUtilities.invokeLater(...)`.
- Konstanta `SIMULASI_DELAY_MS` (default 700 ms) hanya jeda buatan supaya label *Saving...* sempat terlihat saat demo. Isi `0` untuk mematikannya.

### 3. Event Listener
- `ActionListener` pada tombol Tambah, Ubah, Tandai Selesai, Hapus, Refresh, dan tombol Enter di kolom teks.
- `ListSelectionListener` pada tabel: saat baris dipilih, nama tugasnya muncul di kolom input.

## Cara Menjalankan

### Persiapan database
1. Jalankan **XAMPP**, lalu **Start** modul **MySQL**.
2. Buka `http://localhost/phpmyadmin`, tab **Import**, pilih `database.sql`.
   (Opsional: program juga membuat database dan tabel otomatis saat pertama dijalankan.)
3. Jika user/password MySQL berbeda dari default (`root` / kosong), ubah `USER` dan `PASS` di `dao/DatabaseConnection.java`.

### Menambahkan SQL connector (VS Code)
1. Unduh **MySQL Connector/J** (`mysql-connector-j-x.x.x.jar`), pilih *Platform Independent*.
2. Copy file `.jar` ke folder `lib/` pada project.
3. Di VS Code, buka panel **JAVA PROJECTS** > **Referenced Libraries** > klik tanda **+**, lalu pilih file `.jar` tersebut.
4. Buka `src/Main.java`, klik **Run**.

### Lewat terminal (opsional)

```bash
# Linux / macOS
javac -cp "lib/*" -d bin $(find src -name "*.java")
java  -cp "bin:lib/*" Main
```

```powershell
# Windows (PowerShell)
javac -cp "lib/*" -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java  -cp "bin;lib/*" Main
```

## Screenshot

> Ganti file di bawah dengan screenshot dari komputer sendiri (simpan di folder `screenshots/`).

**1. Tampilan awal**

![Tampilan awal](screenshots/01-tampilan-awal.png)

**2. Saat proses berjalan — tombol nonaktif dan label "Saving..."**

![Saving](screenshots/02-saving.png)

**3. Data tersimpan dan tampil di tabel**

![Data tersimpan](screenshots/03-data-tersimpan.png)

**4. Data di database (phpMyAdmin)**

![phpMyAdmin](screenshots/04-phpmyadmin.png)

## Teknologi

- Java (JDK 17 atau lebih baru)
- Java Swing (GUI)
- JDBC dengan MySQL Connector/J
- MySQL (XAMPP)
