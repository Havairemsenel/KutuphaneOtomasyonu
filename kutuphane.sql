DROP TABLE IF EXISTS KULLANICI CASCADE;
DROP TABLE IF EXISTS UYE CASCADE;
DROP TABLE IF EXISTS KITAP CASCADE;
DROP TABLE IF EXISTS KATEGORI CASCADE;
DROP TABLE IF EXISTS ODUNC CASCADE;
DROP TABLE IF EXISTS CEZA CASCADE;
DROP TABLE IF EXISTS LOG_ISLEM CASCADE;
DROP TRIGGER IF EXISTS TR_ODUNC_INSERT ON ODUNC;
DROP TRIGGER IF EXISTS TR_ODUNC_UPDATE_TESLIM ON ODUNC;
DROP TRIGGER IF EXISTS TR_CEZA_INSERT ON CEZA;
DROP TRIGGER IF EXISTS TR_UYE_DELETE_BLOCK ON UYE;
DROP FUNCTION IF EXISTS fn_OduncInsert();
DROP FUNCTION IF EXISTS fn_OduncUpdateTeslim();
DROP FUNCTION IF EXISTS fn_CezaInsert();
DROP FUNCTION IF EXISTS fn_UyeDeleteBlock();
DROP PROCEDURE IF EXISTS sp_YeniOduncVer(INT, INT, INT);
DROP PROCEDURE IF EXISTS sp_KitapTeslimAl(INT, DATE);
DROP PROCEDURE IF EXISTS sp_KitapEkleVeyaGuncelle(INT, TEXT, TEXT, TEXT, INT, INT, INT);
DROP FUNCTION IF EXISTS sp_UyeOzetRapor(INT);
DROP FUNCTION IF EXISTS sp_KitapAra(TEXT, TEXT, INT, INT, INT, BOOLEAN);

CREATE TABLE KULLANICI (
    KullaniciID SERIAL PRIMARY KEY,
    KullaniciAdi TEXT UNIQUE NOT NULL,
    Sifre TEXT NOT NULL,
    Rol TEXT NOT NULL CHECK (Rol IN ('Admin', 'Gorevli'))
);

CREATE TABLE UYE (
    UyeID SERIAL PRIMARY KEY,
    Ad TEXT NOT NULL,
    Soyad TEXT NOT NULL,
    Telefon TEXT NOT NULL CHECK (Telefon ~ '^0[0-9]{10}$'),
    Email TEXT UNIQUE NOT NULL,
    ToplamBorc NUMERIC(10,2) DEFAULT 0
);

CREATE TABLE KATEGORI (
    KategoriID SERIAL PRIMARY KEY,
    KategoriAdi TEXT UNIQUE NOT NULL
);

CREATE TABLE KITAP (
    KitapID SERIAL PRIMARY KEY,
    Baslik TEXT NOT NULL,
    Yazar TEXT NOT NULL,
    Yayinevi TEXT,
    BasimYili INT NOT NULL,
    KategoriID INT NOT NULL,
    ToplamAdet INT NOT NULL DEFAULT 0,
    MevcutAdet INT NOT NULL DEFAULT 0,
    FOREIGN KEY (KategoriID) REFERENCES KATEGORI(KategoriID) ON DELETE CASCADE
);

CREATE TABLE ODUNC (
    OduncID SERIAL PRIMARY KEY,
    UyeID INT NOT NULL,
    KitapID INT NOT NULL,
    AlisTarihi DATE NOT NULL,
	SonTeslimTarihi DATE NOT NULL,
    TeslimTarihi DATE,
    CONSTRAINT fk_odunc_uye FOREIGN KEY (UyeID) REFERENCES UYE(UyeID) ON DELETE CASCADE,
    CONSTRAINT fk_odunc_kitap FOREIGN KEY (KitapID) REFERENCES KITAP(KitapID) ON DELETE CASCADE
);

CREATE TABLE CEZA (
    CezaID SERIAL PRIMARY KEY,
    UyeID INT NOT NULL,
    OduncID INT NOT NULL,
    Tutar NUMERIC(10,2) NOT NULL,
    Tarih DATE NOT NULL DEFAULT CURRENT_DATE,
	Aciklama TEXT,
    CONSTRAINT fk_ceza_uye FOREIGN KEY (UyeID) REFERENCES UYE(UyeID) ON DELETE CASCADE,
    CONSTRAINT fk_ceza_odunc FOREIGN KEY (OduncID) REFERENCES ODUNC(OduncID) ON DELETE CASCADE
);

CREATE TABLE LOG_ISLEM (
    LogID SERIAL PRIMARY KEY,
    UyeID INT,
    IslemTuru TEXT NOT NULL,
    Aciklama TEXT,
    Tarih TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (UyeID) REFERENCES UYE(UyeID) ON DELETE CASCADE
);

INSERT INTO KULLANICI (KullaniciAdi, Sifre, Rol)
VALUES 
('admin1', '1234', 'Admin'),
('gorevli1', 'abcd', 'Gorevli'),
('gorevli2', 'efgh', 'Gorevli'),
('gorevli3', 'ijkl', 'Gorevli'),
('gorevli4', 'mnop', 'Gorevli');

INSERT INTO UYE (Ad, Soyad, Email, Telefon) VALUES
('Ahmet', 'Yılmaz', 'ahmet.yilmaz@bil.omu.edu.tr', '05321234567'),
('Ayşe', 'Demir', 'ayse.demir@bil.omu.edu.tr', '05329876543'),
('Mehmet', 'Kaya', 'mehmet.kaya@bil.omu.edu.tr', '05324567890'),
('Elif', 'Çelik', 'elif.celik@bil.omu.edu.tr', '05325678901'),
('Can', 'Arslan', 'can.arslan@bil.omu.edu.tr', '05326789012'),
('Zeynep', 'Şahin', 'zeynep.sahin@bil.omu.edu.tr', '05327890123'),
('Mert', 'Acar', 'mert.acar@bil.omu.edu.tr', '05328901234'),
('Fatma', 'Koç', 'fatma.koc@bil.omu.edu.tr', '05329012345'),
('Deniz', 'Öztürk', 'deniz.ozturk@bil.omu.edu.tr', '05320123456'),
('Selin', 'Yıldız', 'selin.yildiz@bil.omu.edu.tr', '05321235678');

INSERT INTO KATEGORI (KategoriAdi)
VALUES
('Roman'),
('Bilim'),
('Çocuk'),
('Tarih'),
('Felsefe'),
('Psikoloji'),
('Sanat'),
('Müzik'),
('Şiir'),
('Biyografi'),
('Gezi'),
('Din'),
('Eğitim'),
('Teknoloji'),
('Ekonomi');

INSERT INTO KITAP (Baslik, Yazar, Yayinevi, BasimYili, KategoriID, ToplamAdet, MevcutAdet)
VALUES
('Suç ve Ceza', 'Fyodor Dostoyevski', 'İş Bankası', 1866, 1, 5, 5),
('Zamanın Kısa Tarihi', 'Stephen Hawking', 'Alfa Yayınları', 1988, 2, 6, 6),
('Küçük Prens', 'Antoine de Saint-Exupéry', 'Can Yayınları', 1943, 3, 7, 7),
('Devlet', 'Platon', 'Remzi Kitabevi', -380, 5, 5, 5),
('Nutuk', 'Mustafa Kemal Atatürk', 'Türk Tarih Kurumu', 1927, 4, 3, 3),
('Psikanaliz Üzerine', 'Sigmund Freud', 'Metis', 1900, 6, 4, 4),
('Sanatın Öyküsü', 'E.H. Gombrich', 'Remzi Kitabevi', 1950, 7, 4, 4),
('Müzik Tarihi', 'Ahmet Say', 'Müzik Ansiklopedisi Yayınları', 1990, 8, 4, 4),
('Çile', 'Necip Fazıl Kısakürek', 'Büyük Doğu', 1946, 9, 5, 5),
('Steve Jobs', 'Walter Isaacson', 'Domingo', 2011, 10, 4, 4),
('Seyahatname', 'Evliya Çelebi', 'YKY', 1670, 11, 5, 5),
('Kur’an-ı Kerim ve Açıklamalı Meali', 'Diyanet İşleri', 'Diyanet', 2010, 12, 6, 6),
('Eğitim Üzerine', 'John Dewey', 'Pegem', 1916, 13, 4, 4),
('Yapay Zeka', 'Stuart Russell', 'Springer', 2010, 14, 5, 5),
('Kapital', 'Karl Marx', 'Yordam Kitap', 1867, 15, 4, 4),
('Sefiller', 'Victor Hugo', 'Can Yayınları', 1862, 1, 4, 4),
('Kozmos', 'Carl Sagan', 'Epsilon', 1980, 2, 5, 5),
('Alice Harikalar Diyarında', 'Lewis Carroll', 'İş Bankası', 1865, 3, 6, 6),
('Saf Aklın Eleştirisi', 'Immanuel Kant', 'İdea', 1781, 5, 3, 3),
('İnsanın Anlam Arayışı', 'Viktor Frankl', 'Okuyan Us', 1946, 6, 5, 5),
('Rönesans Sanatı', 'André Chastel', 'YKY', 1968, 7, 3, 3),
('Beethoven', 'Maynard Solomon', 'Pan Yayıncılık', 1977, 8, 2, 2),
('Hayyam Rubaileri', 'Ömer Hayyam', 'İş Bankası', 1100, 9, 3, 3),
('İtalya Günlüğü', 'Goethe', 'Can Yayınları', 1816, 11, 2, 2),
('Kodlama Sanatı', 'Robert C. Martin', 'Pearson', 2008, 14, 4, 4);

CREATE OR REPLACE PROCEDURE sp_YeniOduncVer(
    p_UyeID INT,
    p_KitapID INT,
    p_KullaniciID INT
)
LANGUAGE plpgsql
AS $$
DECLARE
    aktif_odunc_sayisi INT;
    mevcut_adet INT;
BEGIN
    -- 1. Üyenin aktif ödünç sayısını kontrol et
    SELECT COUNT(*) INTO aktif_odunc_sayisi
    FROM ODUNC
    WHERE UyeID = p_UyeID AND TeslimTarihi IS NULL;

    IF aktif_odunc_sayisi >= 5 THEN
        RAISE EXCEPTION 'Üye en fazla 5 aktif ödünç alabilir!';
    END IF;

    -- 2. Kitap stok kontrolü
    SELECT MevcutAdet INTO mevcut_adet
    FROM KITAP
    WHERE KitapID = p_KitapID;

    IF mevcut_adet <= 0 THEN
        RAISE EXCEPTION 'Kitap stokta yok!';
    END IF;

    -- 3. Ödünç kaydı ekle
    INSERT INTO ODUNC (UyeID, KitapID, AlisTarihi, SonTeslimTarihi)
    VALUES (p_UyeID, p_KitapID, CURRENT_DATE, CURRENT_DATE + INTERVAL '15 days');

	
END;
$$;

CREATE OR REPLACE PROCEDURE sp_KitapTeslimAl(
    p_OduncID INT,
    p_TeslimTarihi DATE
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_UyeID INT;
    v_KitapID INT;
    v_SonTeslim DATE;
    gecikme_gun INT;
    ceza_tutar NUMERIC(10,2);
BEGIN
    SELECT UyeID, KitapID, SonTeslimTarihi
    INTO v_UyeID, v_KitapID, v_SonTeslim
    FROM ODUNC
    WHERE OduncID = p_OduncID;

    UPDATE ODUNC
    SET TeslimTarihi = p_TeslimTarihi
    WHERE OduncID = p_OduncID;

    IF p_TeslimTarihi > v_SonTeslim THEN
        gecikme_gun := p_TeslimTarihi - v_SonTeslim;
        ceza_tutar := gecikme_gun * 5;

        INSERT INTO CEZA (UyeID, OduncID, Tutar, Aciklama)
        VALUES (v_UyeID, p_OduncID, ceza_tutar, gecikme_gun || ' gün gecikti');
    END IF;
END;
$$;


CREATE OR REPLACE FUNCTION sp_UyeOzetRapor(p_UyeID INT)
RETURNS TABLE (
    ToplamKitapSayisi INT,
    AktifOduncSayisi INT,
    ToplamCeza NUMERIC
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT
        (SELECT COUNT(*) FROM ODUNC WHERE UyeID = p_UyeID)::INT AS ToplamKitapSayisi,
        (SELECT COUNT(*) FROM ODUNC 
         WHERE UyeID = p_UyeID AND TeslimTarihi IS NULL)::INT AS AktifOduncSayisi,
        COALESCE(
            (SELECT SUM(Tutar) FROM CEZA WHERE UyeID = p_UyeID),
            0
        ) AS ToplamCeza;
END;
$$;


CREATE OR REPLACE PROCEDURE sp_KitapEkleVeyaGuncelle(
    p_KitapID INT,
    p_Baslik TEXT,
    p_Yazar TEXT,
    p_Yayinevi TEXT,
    p_BasimYili INT,
    p_KategoriID INT,
    p_ToplamAdet INT
)
LANGUAGE plpgsql
AS $$
BEGIN
    -- Eğer kitap zaten varsa güncelle
    IF EXISTS (SELECT 1 FROM KITAP WHERE KitapID = p_KitapID) THEN
        UPDATE KITAP
        SET Baslik = p_Baslik,
            Yazar = p_Yazar,
            Yayinevi = p_Yayinevi,
            BasimYili = p_BasimYili,
            KategoriID = p_KategoriID,
            ToplamAdet = p_ToplamAdet,
            MevcutAdet = p_ToplamAdet
        WHERE KitapID = p_KitapID;
    ELSE
        -- Yoksa yeni kitap ekle
        INSERT INTO KITAP (Baslik, Yazar, Yayinevi, BasimYili, KategoriID, ToplamAdet, MevcutAdet)
        VALUES (p_Baslik, p_Yazar, p_Yayinevi, p_BasimYili, p_KategoriID, p_ToplamAdet, p_ToplamAdet);
    END IF;
END;
$$;

CREATE OR REPLACE FUNCTION sp_KitapAra(
    p_Baslik TEXT DEFAULT NULL,
    p_Yazar TEXT DEFAULT NULL,
    p_KategoriID INT DEFAULT NULL,
    p_BasimYiliMin INT DEFAULT NULL,
    p_BasimYiliMax INT DEFAULT NULL,
    p_SadeceMevcut BOOLEAN DEFAULT FALSE
)
RETURNS TABLE (
    KitapID INT,
    Baslik TEXT,
    Yazar TEXT,
    KategoriID INT,
    BasimYili INT,
    MevcutAdet INT
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT k.KitapID, k.Baslik, k.Yazar, k.KategoriID, k.BasimYili, k.MevcutAdet
    FROM KITAP k
    WHERE (p_Baslik IS NULL OR k.Baslik ILIKE '%' || p_Baslik || '%')
      AND (p_Yazar IS NULL OR k.Yazar ILIKE '%' || p_Yazar || '%')
      AND (p_KategoriID IS NULL OR k.KategoriID = p_KategoriID)
      AND (p_BasimYiliMin IS NULL OR k.BasimYili >= p_BasimYiliMin)
      AND (p_BasimYiliMax IS NULL OR k.BasimYili <= p_BasimYiliMax)
      AND (p_SadeceMevcut IS FALSE OR k.MevcutAdet > 0);
END;
$$;

CREATE OR REPLACE FUNCTION fn_OduncInsert()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE KITAP
    SET MevcutAdet = MevcutAdet - 1
    WHERE KitapID = NEW.KitapID;

    INSERT INTO LOG_ISLEM (UyeID, IslemTuru, Aciklama)
    VALUES (NEW.UyeID, 'ODUNC INSERT', 'Yeni ödünç kaydı eklendi. OduncID=' || NEW.OduncID);

    RETURN NEW;
END;
$$;

CREATE TRIGGER TR_ODUNC_INSERT
AFTER INSERT ON ODUNC
FOR EACH ROW
EXECUTE FUNCTION fn_OduncInsert();

CREATE OR REPLACE FUNCTION fn_OduncUpdateTeslim()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.TeslimTarihi IS NOT NULL AND OLD.TeslimTarihi IS NULL THEN
        UPDATE KITAP
        SET MevcutAdet = MevcutAdet + 1
        WHERE KitapID = NEW.KitapID;

        INSERT INTO LOG_ISLEM (UyeID, IslemTuru, Aciklama)
        VALUES (NEW.UyeID, 'ODUNC UPDATE TESLIM', 'Kitap teslim alındı. OduncID=' || NEW.OduncID);
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER TR_ODUNC_UPDATE_TESLIM
AFTER UPDATE ON ODUNC
FOR EACH ROW
EXECUTE FUNCTION fn_OduncUpdateTeslim();

CREATE OR REPLACE FUNCTION fn_CezaInsert()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE UYE
    SET ToplamBorc = ToplamBorc + NEW.Tutar
    WHERE UyeID = NEW.UyeID;

    INSERT INTO LOG_ISLEM (UyeID, IslemTuru, Aciklama)
    VALUES (NEW.UyeID, 'CEZA INSERT', 'Yeni ceza eklendi. CezaID=' || NEW.CezaID);

    RETURN NEW;
END;
$$;

CREATE TRIGGER TR_CEZA_INSERT
AFTER INSERT ON CEZA
FOR EACH ROW
EXECUTE FUNCTION fn_CezaInsert();

CREATE OR REPLACE FUNCTION fn_UyeDeleteBlock()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    aktif_odunc INT;
    toplam_borc NUMERIC(10,2);
BEGIN
    SELECT COUNT(*) INTO aktif_odunc
    FROM ODUNC
    WHERE UyeID = OLD.UyeID AND TeslimTarihi IS NULL;

    SELECT ToplamBorc INTO toplam_borc
    FROM UYE
    WHERE UyeID = OLD.UyeID;

    IF aktif_odunc > 0 OR toplam_borc > 0 THEN
        RAISE EXCEPTION 'Bu üyenin aktif ödünç kaydı veya borcu var, silinemez!';
    END IF;

    RETURN OLD;
END;
$$;

CREATE TRIGGER TR_UYE_DELETE_BLOCK
BEFORE DELETE ON UYE
FOR EACH ROW
EXECUTE FUNCTION fn_UyeDeleteBlock();

CREATE INDEX idx_kitap_baslik ON KITAP(Baslik);
CREATE INDEX idx_kitap_yazar ON KITAP(Yazar);
CREATE INDEX idx_odunc_uye ON ODUNC(UyeID);
CREATE INDEX idx_odunc_kitap ON ODUNC(KitapID);
CREATE INDEX idx_ceza_uye_tarih ON CEZA(UyeID, Tarih);

-- ==========================================
-- VIDEO SENARYOSU ICIN DEMO VERILERI
-- ==========================================

-- 1. Vakit icinde teslim etmis (Ahmet Yilmaz - UyeID:1, KitapID:1 - Suc ve Ceza)
-- Alis: 30 gun once, Teslim: 20 gun once. (Gecikme yok)
INSERT INTO ODUNC (UyeID, KitapID, AlisTarihi, SonTeslimTarihi, TeslimTarihi)
VALUES (1, 1, CURRENT_DATE - 30, CURRENT_DATE - 15, CURRENT_DATE - 20);

-- Trigger insertion sirasinda KitapID=1 Stok -1 yapar.
-- Ancak bu islem bitmis (teslim edilmis) oldugu icin stok tekrar +1 olmali.
-- (Cunku biz UPDATE triggeri calistirmadan direkt TeslimTarihi dolu insert ettik)
UPDATE KITAP SET MevcutAdet = MevcutAdet + 1 WHERE KitapID = 1;


-- 2. Gunu gecirmis ve teslim etmis (Borcu Var) (Ayse Demir - UyeID:2, KitapID:2 - Zamanin Kisa Tarihi)
-- Alis: 60 gun once, Son Teslim: 45 gun once, Teslim: Bugun. (45 gun gecikme)
INSERT INTO ODUNC (UyeID, KitapID, AlisTarihi, SonTeslimTarihi, TeslimTarihi)
VALUES (2, 2, CURRENT_DATE - 60, CURRENT_DATE - 45, CURRENT_DATE);

UPDATE KITAP SET MevcutAdet = MevcutAdet + 1 WHERE KitapID = 2;

-- Cezayi manuel ekliyoruz (Insert ile yaptigimiz icin prosedur calismadi)
-- 45 gun * 5 TL = 225 TL
INSERT INTO CEZA (UyeID, OduncID, Tutar, Tarih, Aciklama) 
VALUES (2, (SELECT MAX(OduncID) FROM ODUNC WHERE UyeID=2), 225.00, CURRENT_DATE, '45 gun gecikme');


-- 3. Gunu gecirmis ve teslim etmis (Borcu Var) (Mehmet Kaya - UyeID:3, KitapID:3 - Kucuk Prens)
-- Alis: 40 gun once, Son Teslim: 25 gun once, Teslim: 20 gun once. (5 gun gecikme)
INSERT INTO ODUNC (UyeID, KitapID, AlisTarihi, SonTeslimTarihi, TeslimTarihi)
VALUES (3, 3, CURRENT_DATE - 40, CURRENT_DATE - 25, CURRENT_DATE - 20);

UPDATE KITAP SET MevcutAdet = MevcutAdet + 1 WHERE KitapID = 3;

-- 5 gun * 5 TL = 25 TL
INSERT INTO CEZA (UyeID, OduncID, Tutar, Tarih, Aciklama)
VALUES (3, (SELECT MAX(OduncID) FROM ODUNC WHERE UyeID=3), 25.00, CURRENT_DATE - 20, '5 gun gecikme');


-- 4. Teslim Alinmamis (Elif Celik - UyeID:4, KitapID:4 - Devlet)
-- Alis: 20 gun once. Son Teslim: 5 gun once. (SU AN GECIKMEDE)
-- Videoda "Teslim Al" butonuna basinca ceza cikacak.
INSERT INTO ODUNC (UyeID, KitapID, AlisTarihi, SonTeslimTarihi, TeslimTarihi)
VALUES (4, 4, CURRENT_DATE - 20, CURRENT_DATE - 5, NULL);

-- Bu aktif oldugu icin stok duzeltmeye gerek yok (Zaten -1 olarak kalmali).