package veriDepolamaPkg;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Stack;

public class BagliListeOgrenci {
    // 1. Veri Yapisi: Ogrencileri sirali tutmak ve listelemek (JTable / dosya yazma) icin
    private ArrayList<OgrenciEleman> liste;

    // 2. Veri Yapisi: Okul numarasina gore hizli arama (O(1)) ve ayni no engelini kontrol etmek icin
    private HashMap<String, OgrenciEleman> numaraHaritasi;

    // 3. Veri Yapisi: Silinen son ogrencileri LIFO mantigiyla tutup geri almak (Undo) icin
    private Stack<OgrenciEleman> silinenlerYigini;

    public BagliListeOgrenci() {
        this.liste = new ArrayList<>();
        this.numaraHaritasi = new HashMap<>();
        this.silinenlerYigini = new Stack<>();
    }

    // Buyuk/kucuk harf ve bosluk farklarini engellemek icin standart anahtar uretir
    private String anahtarHazirla(String okulNo) {
        if (okulNo == null) return "";
        return okulNo.trim().toLowerCase(Locale.ROOT);
    }

    public ArrayList<OgrenciEleman> getListe() {
        return liste;
    }

    // Eski cagrilarla uyum icin ilk elemani dondurur
    public OgrenciEleman getBas() {
        return liste.isEmpty() ? null : liste.get(0);
    }

    public int getElemanSayisi() {
        return liste.size();
    }

    public int getSilinenSayisi() {
        return silinenlerYigini.size();
    }

    public boolean okulNoVarMi(String okulNo) {
        String anahtar = anahtarHazirla(okulNo);
        return !anahtar.isEmpty() && numaraHaritasi.containsKey(anahtar);
    }

    // Yeni ogrenciyi hem ArrayList'e hem HashMap'e ekler (ayni okul no varsa eklemez)
    public void ekle(OgrenciEleman yeni) {
        if (yeni == null) return;
        String anahtar = anahtarHazirla(yeni.getOkulNo());
        if (anahtar.isEmpty() || numaraHaritasi.containsKey(anahtar)) return;

        liste.add(yeni);
        numaraHaritasi.put(anahtar, yeni);
    }

    // Okul numarasina gore ogrenciyi siler ve geri alinabilmesi icin Stack'e ekler
    public OgrenciEleman sil(String okulNo) {
        String anahtar = anahtarHazirla(okulNo);
        if (anahtar.isEmpty()) return null;

        OgrenciEleman silinecek = numaraHaritasi.remove(anahtar);
        if (silinecek == null) return null;

        liste.remove(silinecek);
        silinenlerYigini.push(silinecek);
        return silinecek;
    }

    // Stack'teki en son silinen ogrenciyi listeye ve haritaya geri yukler (Undo)
    public OgrenciEleman sonSilineniGeriAl() {
        if (silinenlerYigini.isEmpty()) return null;

        OgrenciEleman geriAlinan = silinenlerYigini.pop();
        String anahtar = anahtarHazirla(geriAlinan.getOkulNo());
        if (anahtar.isEmpty() || numaraHaritasi.containsKey(anahtar)) return null;

        liste.add(geriAlinan);
        numaraHaritasi.put(anahtar, geriAlinan);
        return geriAlinan;
    }

    // Okul no ile ogrenciyi bulup bilgilerini gunceller; yeni no baskasina aitse false doner
    public boolean guncelle(String eskiNo, String yeniNo, String ad, String soyad,
                            String bolum, int sinif, double gano, int ceza, String durum) {
        String eskiAnahtar = anahtarHazirla(eskiNo);
        String yeniAnahtar = anahtarHazirla(yeniNo);
        if (eskiAnahtar.isEmpty() || yeniAnahtar.isEmpty()) return false;

        OgrenciEleman hedef = numaraHaritasi.get(eskiAnahtar);
        if (hedef == null) return false;

        if (!eskiAnahtar.equals(yeniAnahtar) && numaraHaritasi.containsKey(yeniAnahtar)) {
            return false;
        }

        if (!eskiAnahtar.equals(yeniAnahtar)) {
            numaraHaritasi.remove(eskiAnahtar);
            numaraHaritasi.put(yeniAnahtar, hedef);
        }

        hedef.setOkulNo(yeniNo.trim());
        hedef.setAd(ad);
        hedef.setSoyad(soyad);
        hedef.setBolum(bolum);
        hedef.setSinif(sinif);
        hedef.setGano(gano);
        hedef.setDurum(durum);
        hedef.setCezaSayisi(ceza);
        return true;
    }

    // Okul numarasina gore HashMap uzerinden O(1) hizinda arama yapar
    public OgrenciEleman okulNoIleBul(String okulNo) {
        String anahtar = anahtarHazirla(okulNo);
        if (anahtar.isEmpty()) return null;
        return numaraHaritasi.get(anahtar);
    }

    // Dizi bekleyen siniflarla uyum icin ArrayList'i OgrenciEleman[] dizisine cevirir
    public OgrenciEleman[] diziyeCevir() {
        return liste.toArray(new OgrenciEleman[0]);
    }

    // Dosyadan yeniden yukleme yaparken tum veri yapilarini temizler
    public void temizle() {
        liste.clear();
        numaraHaritasi.clear();
        silinenlerYigini.clear();
    }

    // Uc veri yapisini da (ArrayList, HashMap, Stack) test etmek icin main metodu
    public static void main(String[] args) {
        BagliListeOgrenci depo = new BagliListeOgrenci();
        depo.ekle(new OgrenciEleman("02230201014", "Ahmet", "Yılmaz", "Bilgisayar Mühendisliği", 2, 3.45, 0, "Aktif"));
        depo.ekle(new OgrenciEleman("02220205011", "Mehmet", "Demir", "Yazılım Mühendisliği", 3, 2.65, 3, "Aktif"));
        depo.ekle(new OgrenciEleman("02210203042", "Burak", "Çelik", "Makine Mühendisliği", 4, 1.95, 5, "Aktif"));

        // Ayni okul no testi (HashMap engellemeli)
        depo.ekle(new OgrenciEleman("02230201014", "Tekrar", "Kayit", "Test", 1, 2.00, 0, "Aktif"));
        System.out.println("Toplam Kayit (tekrar eklenmemeli): " + depo.getElemanSayisi());

        // Hizli arama testi (HashMap)
        OgrenciEleman bulunan = depo.okulNoIleBul("02220205011");
        System.out.println("Bulunan: " + (bulunan != null ? bulunan.dosyaSatirinaCevir() : "Yok"));

        // Silme ve geri alma testi (Stack)
        depo.sil("02220205011");
        System.out.println("Silme sonrasi kayit: " + depo.getElemanSayisi()
                + " | Geri alinabilir (Stack): " + depo.getSilinenSayisi());

        depo.sonSilineniGeriAl();
        System.out.println("Geri alma sonrasi kayit: " + depo.getElemanSayisi()
                + " | Geri alinabilir (Stack): " + depo.getSilinenSayisi());

        System.out.println("--- Guncel Liste ---");
        for (OgrenciEleman o : depo.diziyeCevir()) {
            System.out.println(o.dosyaSatirinaCevir());
        }
    }
}