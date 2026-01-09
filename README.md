# Kütüphane Yönetim Sistemi

Bu proje, Veritabanı Yönetim Sistemleri dersi final ödevi için geliştirilmiş kapsamlı bir **Kütüphane Yönetim Sistemi** uygulamasıdır. Java Swing (GUI) ve PostgreSQL kullanılarak geliştirilmiştir.

## Özellikler

### Temel Özellikler
*   **Kullanıcı Girişi:** Admin ve Görevli rolleri ile güvenli giriş.
*   **Üye Yönetimi:** Üye ekleme, silme, güncelleme ve arama.
*   **Kitap Yönetimi:** Kitap stok takibi, ekleme, güncelleme ve silme.
*   **Ödünç/Teslim İşlemleri:**
    *   Üyeye kitap ödünç verme (Stok ve Limit kontrolü).
    *   Kitap teslim alma ve **Gecikme Cezası** hesaplama.
*   **Raporlama:**
    *   İki tarih arası ödünç raporları.
    *   Geciken kitaplar listesi.
    *   En çok okunan kitaplar istatistiği.

### Bonus Özellikler
*   **Kategori Yönetimi:** Kitap kategorilerini yönetmek için ayrı ekran.
*   **Dinamik Sorgu:** Çoklu filtreleme seçenekleri (Yazar, Yıl, Kategori vb.).
*   **Dışa Aktarma:** Verileri **Excel** ve **PDF** formatında kaydetme.
*   **Dinamik Sıralama:** Tabloları istenilen sütuna göre artan/azalan sıralama.

---

## Kurulum ve Çalıştırma

### 1. Veritabanı Kurulumu
1.  **PostgreSQL**'in kurulu olduğundan emin olun.
2.  `kutuphane` adında bir veritabanı oluşturun:
    ```sql
    CREATE DATABASE kutuphane;
    ```
3.  Proje klasöründeki `kutuphane.sql` dosyasını içe aktarın (Import):
    ```bash
    psql -U postgres -d kutuphane -f kutuphane.sql
    ```

### 2. Bağlantı Ayarları
`src/DatabaseConnection.java` dosyasındaki ayarları kontrol edin:
```java
private static final String URL = "jdbc:postgresql://localhost:5432/kutuphane";
private static final String USER = "postgres";
private static final String PASSWORD = "YOUR_PASSWORD"; // Şifrenizi buraya girin
```

### 3. Derleme ve Çalıştırma
Proje kök dizininde terminali açın ve şu komutları çalıştırın:

**Derleme:**
```bash
cd src
javac -cp ".;../lib/*" Main.java
```

**Çalıştırma:**
```bash
java -cp ".;../lib/*" Main
```

---

## Varsayılan Giriş Bilgileri

| Rol      | Kullanıcı Adı | Şifre  |
| :---     | :---          | :---   |
| **Admin**    | `admin1`      | `1234` |
| **Görevli**  | `gorevli1`    | `abcd` |

---

## Proje Tanıtım Videosu
Projenin detaylı anlatımı ve kullanım senaryoları için YouTube videomuzu izleyebilirsiniz:
**[Video Linkini Buraya Yapıştırın]**

---

## Geliştirici Ekip
*   **Ad Soyad:** Hava İrem Şenel
*   **Öğrenci No:** 23060550
