package veriDepolamaPkg;

import java.util.Locale;

public class OgrenciEleman {
    // Kapsulleme : Degiskenler private tanimlandi, kontrolsuz degisim yapılmasın diye
    private String okulNo;
    private String ad;
    private String soyad;
    private String bolum;
    private int sinif;
    private double gano;
    private int cezaSayisi;
    private String durum;

    // Tek yonlu bagli liste icin sonraki dugum referansi, hazır liste kullanmadıgımız icin
    OgrenciEleman sonraki;

    // boş listede en başta tanımlananlar.
    public OgrenciEleman() {
        this("", "", "", "Bilgisayar Mühendisliği", 1, 0.0, 0, "Aktif");
    }

    // bilgilere göre yeni ogrenci nesnesi olusturan kurucu metot
    public OgrenciEleman(String okulNo, String ad, String soyad, String bolum,
                         int sinif, double gano, int cezaSayisi, String durum) {
        this.okulNo = temizle(okulNo);
        this.ad = temizle(ad);
        this.soyad = temizle(soyad);
        this.bolum = temizle(bolum);
        this.sinif = sinif;
        this.gano = gano;
        this.cezaSayisi = Math.max(0, cezaSayisi);
        this.durum = disiplinDurumuHesapla(this.cezaSayisi, temizle(durum));
        this.sonraki = null;
    }

    // Disiplin Kurali: 3 de uzaklaştırma 5 de atılma
    public static String disiplinDurumuHesapla(int ceza, String mevcutDurum) {
        if (ceza >= 5) {
            return "Okuldan Atıldı";
        }
        if (ceza >= 3) {
            return "1 Hafta Uzaklaştırma";
        }
        if ("Okuldan Atıldı".equals(mevcutDurum) || "1 Hafta Uzaklaştırma".equals(mevcutDurum)) {
            return "Aktif";
        }
        return (mevcutDurum == null || mevcutDurum.isEmpty()) ? "Aktif" : mevcutDurum;
    }

    // Dosyadaki kayıtlarda ; oldugu icin kullanıcı ; girerse , yapar düzen saglar.
    private String temizle(String metin) {
        return (metin == null) ? "" : metin.trim().replace(";", ",");
    }

    // Ogrenci bilgisini araya ; koyarak tek satırda yazdırır
    public String dosyaSatirinaCevir() {
        return okulNo + ";" + ad + ";" + soyad + ";" + bolum + ";"
                + sinif + ";" + String.format(Locale.US, "%.2f", gano) + ";"
                + cezaSayisi + ";" + durum;
    }

    // Getter ve Setter metotlari deger okuma(get) ve güncellemek(set) için kullanılır.
    public String getOkulNo() { return okulNo; }
    public void setOkulNo(String okulNo) { this.okulNo = temizle(okulNo); }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = temizle(ad); }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = temizle(soyad); }

    public String getBolum() { return bolum; }
    public void setBolum(String bolum) { this.bolum = temizle(bolum); }

    public int getSinif() { return sinif; }
    public void setSinif(int sinif) { this.sinif = sinif; }

    public double getGano() { return gano; }
    public void setGano(double gano) { this.gano = gano; }

    public int getCezaSayisi() { return cezaSayisi; }
    public void setCezaSayisi(int cezaSayisi) {
        this.cezaSayisi = Math.max(0, cezaSayisi);
        this.durum = disiplinDurumuHesapla(this.cezaSayisi, this.durum);
    }

    public String getDurum() { return durum; }
    public void setDurum(String durum) {
        this.durum = disiplinDurumuHesapla(this.cezaSayisi, temizle(durum));
    }
}
