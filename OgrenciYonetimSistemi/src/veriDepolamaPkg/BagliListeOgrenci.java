package veriDepolamaPkg;

import java.util.ArrayList;

public class BagliListeOgrenci {
    private ArrayList<OgrenciEleman> liste;

    public BagliListeOgrenci() {
        this.liste = new ArrayList<>();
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

    // Yeni eklenen ogrenciyi ArrayList'in sonuna ekler
    public void ekle(OgrenciEleman yeni) {
        if (yeni == null) return;
        liste.add(yeni);
    }

    // Okul numarasina gore secilen ogrenciyi siler
    public OgrenciEleman sil(String okulNo) {
        if (okulNo == null) return null;
        String arananNo = okulNo.trim();

        for (int i = 0; i < liste.size(); i++) {
            OgrenciEleman mevcut = liste.get(i);
            if (mevcut.getOkulNo() != null && mevcut.getOkulNo().equalsIgnoreCase(arananNo)) {
                return liste.remove(i);
            }
        }
        return null;
    }

    // Okul no ile ogrenciyi bulup uzerinde ogrenci bilgilerini gunceller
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

    // Okul numarasina gore ogrenci arar bulamazsa null dondurur
    public OgrenciEleman okulNoIleBul(String okulNo) {
        if (okulNo == null) return null;
        String arananNo = okulNo.trim();

        for (OgrenciEleman mevcut : liste) {
            if (mevcut.getOkulNo() != null && mevcut.getOkulNo().equalsIgnoreCase(arananNo)) {
                return mevcut;
            }
        }
        return null;
    }

    // Dizi bekleyen siniflarla uyum icin ArrayList'i OgrenciEleman[] dizisine cevirir
    public OgrenciEleman[] diziyeCevir() {
        return liste.toArray(new OgrenciEleman[0]);
    }

    // 'main metodu yok' hatasi verdigi icin test amacli kod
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