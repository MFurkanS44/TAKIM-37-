package veriDepolamaPkg;

import java.util.Locale;

public class Paket1Kontrol {
    // Arayuzdeki JComboBox bileseni icin hazir bolum listesi (istege bagli kullanilir)
    public static final String[] VARSAYILAN_BOLUMLER = {
        "Bilgisayar Mühendisliği",
        "Yazılım Mühendisliği",
        "Elektrik-Elektronik Mühendisliği",
        "Makine Mühendisliği",
        "İnşaat Mühendisliği",
        "Endüstri Mühendisliği"
    };

    // Metin halindeki GANO degerini double'a cevirir (virgul veya nokta destekler; hataliysa null doner)
    public static Double ganoMetindenCevir(String metin) {
        if (metin == null) return null;
        String temiz = metin.trim().replace(",", ".");
        if (temiz.isEmpty() || !temiz.matches("[-+]?\\d+(\\.\\d+)?")) return null;
        try {
            double deger = Double.parseDouble(temiz);
            return Double.isFinite(deger) ? deger : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Metin halindeki sinif veya ceza degerini int'e cevirir (hataliysa null doner)
    public static Integer tamSayiMetindenCevir(String metin) {
        if (metin == null) return null;
        String temiz = metin.trim();
        if (temiz.isEmpty()) return null;
        try {
            return Integer.parseInt(temiz);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String okulNoKontrol(String okulNo) {
        if (okulNo == null || okulNo.trim().isEmpty()) {
            return "Okul numarası boş bırakılamaz.";
        }
        String temiz = okulNo.trim();
        if (!temiz.matches("\\d+")) {
            return "Okul numarası sadece rakamlardan oluşmalıdır.";
        }
        // Okulunuz sabit hane kullaniyorsa (ornegin 11 hane) bu araligi daraltabilirsiniz
        if (temiz.length() < 5 || temiz.length() > 15) {
            return "Okul numarası 5 ile 15 hane arasında olmalıdır.";
        }
        return null;
    }

    public static String adSoyadKontrol(String deger, String alanAdi) {
        if (deger == null || deger.trim().isEmpty()) {
            return alanAdi + " boş bırakılamaz.";
        }
        String temiz = deger.trim();
        if (temiz.length() < 2) {
            return alanAdi + " en az 2 karakter olmalıdır.";
        }
        if (temiz.contains(";")) {
            return alanAdi + " ';' karakteri içeremez.";
        }
        if (!temiz.matches("[a-zA-ZçÇğĞıİöÖşŞüÜ\\s'-]+")) {
            return alanAdi + " sadece harf içerebilir.";
        }
        return null;
    }

    public static String bolumKontrol(String bolum) {
        if (bolum == null || bolum.trim().isEmpty()) {
            return "Bölüm alanı boş bırakılamaz.";
        }
        String temiz = bolum.trim();
        if (temiz.length() < 2) {
            return "Bölüm adı en az 2 karakter olmalıdır.";
        }
        if (temiz.contains(";")) {
            return "Bölüm adı ';' karakteri içeremez.";
        }
        return null;
    }

    public static String sinifKontrol(int sinif) {
        // Hazirlik dahil edilecekse 0 ile 4, uzatma yillari icin 1 ile 6 yapilabilir
        if (sinif < 1 || sinif > 4) {
            return "Sınıf 1 ile 4 arasında olmalıdır.";
        }
        return null;
    }

    public static String ganoKontrol(double gano) {
        if (!Double.isFinite(gano) || gano < 0.0 || gano > 4.0) {
            return "GANO 0.00 ile 4.00 arasında olmalıdır.";
        }
        return null;
    }

    public static String cezaKontrol(int cezaSayisi) {
        if (cezaSayisi < 0) {
            return "Ceza sayısı negatif olamaz.";
        }
        return null;
    }

    // Ortak alan kontrolleri (ekleme ve guncelleme ayni kurallari kullanir)
    private static String ortakAlanKontrol(String okulNo, String ad, String soyad,
                                           String bolum, String sinifMetin,
                                           String ganoMetin, String cezaMetin) {
        String hata;

        hata = okulNoKontrol(okulNo);
        if (hata != null) return hata;

        hata = adSoyadKontrol(ad, "Ad");
        if (hata != null) return hata;

        hata = adSoyadKontrol(soyad, "Soyad");
        if (hata != null) return hata;

        hata = bolumKontrol(bolum);
        if (hata != null) return hata;

        Integer sinif = tamSayiMetindenCevir(sinifMetin);
        if (sinif == null) return "Sınıf geçerli bir tam sayı olmalıdır.";
        hata = sinifKontrol(sinif);
        if (hata != null) return hata;

        Double gano = ganoMetindenCevir(ganoMetin);
        if (gano == null) return "GANO geçerli bir sayı olmalıdır (ör. 3.25).";
        hata = ganoKontrol(gano);
        if (hata != null) return hata;

        Integer ceza = tamSayiMetindenCevir(cezaMetin);
        if (ceza == null) return "Ceza sayısı geçerli bir tam sayı olmalıdır.";
        hata = cezaKontrol(ceza);
        if (hata != null) return hata;

        return null;
    }

    // Yeni ogrenci eklemeden once cagrilir; hata yoksa null, varsa Turkce mesaj doner
    public static String yeniOgrenciKontrol(String okulNo, String ad, String soyad,
                                              String bolum, String sinifMetin,
                                              String ganoMetin, String cezaMetin,
                                              BagliListeOgrenci depo) {
        String hata = ortakAlanKontrol(okulNo, ad, soyad, bolum, sinifMetin, ganoMetin, cezaMetin);
        if (hata != null) return hata;

        if (depo != null && depo.okulNoVarMi(okulNo)) {
            return "Bu okul numarası zaten kayıtlı.";
        }
        return null;
    }

    // Ogrenci guncellemeden once cagrilir; ayni no korunabilir ama baskasinin nosu alinamaz
    public static String guncellemeKontrol(String eskiNo, String yeniNo, String ad, String soyad,
                                           String bolum, String sinifMetin,
                                           String ganoMetin, String cezaMetin,
                                           BagliListeOgrenci depo) {
        String hata = ortakAlanKontrol(yeniNo, ad, soyad, bolum, sinifMetin, ganoMetin, cezaMetin);
        if (hata != null) return hata;

        if (depo != null) {
            if (!depo.okulNoVarMi(eskiNo)) {
                return "Güncellenecek öğrenci bulunamadı.";
            }
            String eskiAnahtar = eskiNo.trim().toLowerCase(Locale.ROOT);
            String yeniAnahtar = yeniNo.trim().toLowerCase(Locale.ROOT);
            if (!eskiAnahtar.equals(yeniAnahtar) && depo.okulNoVarMi(yeniNo)) {
                return "Yeni okul numarası başka bir öğrenciye ait.";
            }
        }
        return null;
    }
}