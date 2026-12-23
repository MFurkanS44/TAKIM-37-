package veriDepolamaPkg;

import java.util.Locale;

public class OgrenciEleman {
    // Kapsulleme: Degiskenler private tanimlandi, kontrolsuz degisim yapilmasin diye
    private String okulNo;
    private String ad;
    private String soyad;
    private String bolum;
    private int sinif;
    private double gano;
    private int cezaSayisi;
    private String durum;

    // Varsayilan degerlerle bos ogrenci nesnesi olusturur
    public OgrenciEleman() {
        this("", "", "", "Bilgisayar Mühendisliği", 1, 0.0, 0, "Aktif");
    }

    // Bilgilere gore yeni ogrenci nesnesi olusturan kurucu metot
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
    }

    // Disiplin Kurali: 3 de uzaklastirma, 5 de atilma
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

    // Dosya duzenini bozacak ; ve satir sonu karakterlerini temizler
    private String temizle(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.trim()
                .replace(";", ",")
                .replace("\r", " ")
                .replace("\n", " ");
    }

    // Ogrenci bilgisini araya ; koyarak tek satir metne cevirir (.txt yazma icin)
    public String dosyaSatirinaCevir() {
        return okulNo + ";" + ad + ";" + soyad + ";" + bolum + ";"
                + sinif + ";" + String.format(Locale.US, "%.2f", gano) + ";"
                + cezaSayisi + ";" + durum;
    }

    // .txt dosyasindan okunan tek satiri OgrenciEleman nesnesine cevirir (hataliysa null doner)
    public static OgrenciEleman satirdanOlustur(String satir) {
        if (satir == null) {
            return null;
        }
        String temizSatir = satir.replace("\uFEFF", "").trim();
        if (temizSatir.isEmpty()) {
            return null;
        }

        // -1 parametresi sondaki bos alanin kaybolmasini engeller
        String[] parcalar = temizSatir.split(";", -1);
        if (parcalar.length != 8 || parcalar[0].trim().isEmpty()) {
            return null;
        }

        try {
            int sinif = Integer.parseInt(parcalar[4].trim());
            double gano = Double.parseDouble(parcalar[5].trim().replace(",", "."));
            int cezaSayisi = Integer.parseInt(parcalar[6].trim());

            return new OgrenciEleman(
                    parcalar[0],
                    parcalar[1],
                    parcalar[2],
                    parcalar[3],
                    sinif,
                    gano,
                    cezaSayisi,
                    parcalar[7]
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Getter ve Setter metotlari deger okuma (get) ve guncelleme (set) icin kullanilir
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