package veriDepolamaPkg;

public class OgrenciVeriTest {
    public static void main(String[] args) {
        BagliListeOgrenci depo = new BagliListeOgrenci();

        System.out.println("=== 1. Veri Yapilari Testi (ArrayList, HashMap, Stack) ===");
        depo.ekle(new OgrenciEleman("02230201014", "Ahmet", "Yılmaz", "Bilgisayar Mühendisliği", 2, 3.45, 0, "Aktif"));
        depo.ekle(new OgrenciEleman("02220205011", "Mehmet", "Demir", "Yazılım Mühendisliği", 3, 2.65, 3, "Aktif"));
        depo.ekle(new OgrenciEleman("02210203042", "Burak", "Çelik", "Makine Mühendisliği", 4, 1.95, 5, "Aktif"));
        depo.ekle(new OgrenciEleman("02230201014", "Tekrar", "Deneme", "Test", 1, 2.00, 0, "Aktif"));

        System.out.println("Kayit sayisi (3 olmali): " + depo.getElemanSayisi());

        OgrenciEleman bulunan = depo.okulNoIleBul("02220205011");
        System.out.println("HashMap arama: " + (bulunan != null ? bulunan.getAd() + " - " + bulunan.getDurum() : "Bulunamadi"));

        // Guncelleme ve otomatik disiplin kurali kontrolu (ceza 0 -> 3)
        boolean guncellendi = depo.guncelle("02230201014", "02230201014", "Ahmet", "Yılmaz",
                "Bilgisayar Mühendisliği", 2, 3.50, 3, "Aktif");
        System.out.println("Guncelleme: " + guncellendi + " | Yeni durum: "
                + depo.okulNoIleBul("02230201014").getDurum());

        // Silme ve Stack LIFO geri alma testi
        depo.sil("02220205011");
        depo.sil("02210203042");
        System.out.println("2 silme sonrasi -> Kayit: " + depo.getElemanSayisi()
                + " | Stack: " + depo.getSilinenSayisi());

        OgrenciEleman ilkGeri = depo.sonSilineniGeriAl();
        OgrenciEleman ikinciGeri = depo.sonSilineniGeriAl();
        System.out.println("1. Geri alinan (Burak olmali): " + (ilkGeri != null ? ilkGeri.getAd() : "Yok"));
        System.out.println("2. Geri alinan (Mehmet olmali): " + (ikinciGeri != null ? ikinciGeri.getAd() : "Yok"));
        System.out.println("Bos Stack geri alma (null olmali): " + depo.sonSilineniGeriAl());

        System.out.println("\n=== 2. Dosya Satirindan Nesneye Cevirme Testi ===");
        OgrenciEleman gecerli = OgrenciEleman.satirdanOlustur(
                "02230201014;Ahmet;Yılmaz;Bilgisayar Mühendisliği;2;3.45;0;Aktif");
        OgrenciEleman virgulluVeBom = OgrenciEleman.satirdanOlustur(
                "\uFEFF02200201099;Ayşe;Kaya;İnşaat Mühendisliği;4;3,25;1;Aktif");
        OgrenciEleman bozuk = OgrenciEleman.satirdanOlustur("bozuk;eksik;satir");

        System.out.println("Gecerli satir: " + (gecerli != null ? gecerli.dosyaSatirinaCevir() : "HATA"));
        System.out.println("BOM + virgullu GANO: " + (virgulluVeBom != null ? virgulluVeBom.dosyaSatirinaCevir() : "HATA"));
        System.out.println("Bozuk satir (null olmali): " + bozuk);

        System.out.println("\n=== 3. Paket1Kontrol Dogrulama Testi ===");
        System.out.println("Gecerli kayit (null olmali): "
                + Paket1Kontrol.yeniOgrenciKontrol("02240201055", "Zeynep", "Aydın", "Endüstri Mühendisliği", "1", "3,10", "0", depo));
        System.out.println("Tekrar okul no: "
                + Paket1Kontrol.yeniOgrenciKontrol("02230201014", "Ali", "Veli", "Makine Mühendisliği", "2", "2.50", "0", depo));
        System.out.println("Hatali GANO (4.50): "
                + Paket1Kontrol.yeniOgrenciKontrol("02240201056", "Ali", "Veli", "Makine Mühendisliği", "2", "4.50", "0", depo));
        System.out.println("Hatali okul no (harfli): "
                + Paket1Kontrol.yeniOgrenciKontrol("22A01056", "Ali", "Veli", "Makine Mühendisliği", "2", "2.50", "0", depo));
        System.out.println("Guncellemede kendi no (null olmali): "
                + Paket1Kontrol.guncellemeKontrol("02230201014", "02230201014", "Ahmet", "Yılmaz", "Bilgisayar Mühendisliği", "2", "3.50", "1", depo));
        System.out.println("Guncellemede baskasinin no: "
                + Paket1Kontrol.guncellemeKontrol("02230201014", "02220205011", "Ahmet", "Yılmaz", "Bilgisayar Mühendisliği", "2", "3.50", "1", depo));
    }
}