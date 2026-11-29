package veriDepolamaPkg;

public class BagliListeOgrenci {
    private OgrenciEleman bas;
    private int elemanSayisi;

    public OgrenciEleman getBas() {
        return bas;
    }

    public int getElemanSayisi() {
        return elemanSayisi;
    }

    // yeni eklenen ogrenciyi listenin sonuna while dongusu ile gidip ekler.
    public void ekle(OgrenciEleman yeni) {
        if (yeni == null) return;
        yeni.sonraki = null;
        if (bas == null) {
            bas = yeni;
        } else {
            OgrenciEleman gecici = bas;
            while (gecici.sonraki != null) {
                gecici = gecici.sonraki;
            }
            gecici.sonraki = yeni;
        }
        elemanSayisi++;
    }

    // Okul numarasina gore secilen ogrenciyi siler 
    public OgrenciEleman sil(String okulNo) {
        if (bas == null || okulNo == null) return null;

        if (bas.getOkulNo().equalsIgnoreCase(okulNo.trim())) {
            OgrenciEleman silinen = bas;
            bas = bas.sonraki;
            elemanSayisi--;
            return silinen;
        }

        OgrenciEleman onceki = bas;
        OgrenciEleman mevcut = bas.sonraki;
        while (mevcut != null) {
            if (mevcut.getOkulNo().equalsIgnoreCase(okulNo.trim())) {
                onceki.sonraki = mevcut.sonraki;
                elemanSayisi--;
                return mevcut;
            }
            onceki = mevcut;
            mevcut = mevcut.sonraki;
        }
        return null;
    }

    // Bagli liste okul no ile ogrenciyi bulup uzerinde ogrenci bilgilerini gunceller
    public boolean guncelle(String eskiNo, String yeniNo, String ad, String soyad,
                            String bolum, int sinif, double gano, int ceza, String durum) {
        OgrenciEleman hedef = okulNoIleBul(eskiNo);
        if (hedef == null) return false;

        hedef.setOkulNo(yeniNo);
        hedef.setAd(ad);
        hedef.setSoyad(soyad);
        hedef.setBolum(bolum);
        hedef.setSinif(sinif);
        hedef.setGano(gano);
        hedef.setDurum(durum);
        hedef.setCezaSayisi(ceza);
        return true;
    }

    // Okul numarasina gore ogrenci arar bulamazsa null donderir.
    public OgrenciEleman okulNoIleBul(String okulNo) {
        if (okulNo == null) return null;
        OgrenciEleman gecici = bas;
        while (gecici != null) {
            if (gecici.getOkulNo().equalsIgnoreCase(okulNo.trim())) {
                return gecici;
            }
            gecici = gecici.sonraki;
        }
        return null;
    }

    // ArrayList kullanmadıgımız icin diziye (OgrenciEleman[]) aktardık yazdırma ve listeleme icin
    public OgrenciEleman[] diziyeCevir() {
        OgrenciEleman[] dizi = new OgrenciEleman[elemanSayisi];
        OgrenciEleman gecici = bas;
        int i = 0;
        while (gecici != null && i < elemanSayisi) {
            dizi[i++] = gecici;
            gecici = gecici.sonraki;
        }
        return dizi;
    }

    // 'main metodu yok' hatası verdigi icin test amaclı kod
    public static void main(String[] args) {
        BagliListeOgrenci liste = new BagliListeOgrenci();
        liste.ekle(new OgrenciEleman("02230201014", "Ahmet", "Yılmaz", "Bilgisayar Mühendisliği", 2, 3.45, 0, "Aktif"));
        liste.ekle(new OgrenciEleman("02220205011", "Mehmet", "Demir", "Yazılım Mühendisliği", 3, 2.65, 3, "Aktif"));
        liste.ekle(new OgrenciEleman("02210203042", "Burak", "Çelik", "Makine Mühendisliği", 4, 1.95, 5, "Aktif"));

        System.out.println("Toplam Kayit: " + liste.getElemanSayisi());
        for (OgrenciEleman o : liste.diziyeCevir()) {
            System.out.println(o.dosyaSatirinaCevir());
        }
    }
}