package arayuzVeDosyaPkg;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import veriDepolamaPkg.BagliListeOgrenci;
import veriDepolamaPkg.OgrenciEleman;

public class DosyaYonetici {

    public static final String VARSAYILAN_DOSYA = "ogrenciler.txt";
    private final String dosyaYolu;

    public DosyaYonetici() {
        this(VARSAYILAN_DOSYA);
    }

    public DosyaYonetici(String dosyaYolu) {
        this.dosyaYolu = (dosyaYolu == null || dosyaYolu.trim().isEmpty())
                ? VARSAYILAN_DOSYA
                : dosyaYolu.trim();
    }

    public String getDosyaYolu() {
        return dosyaYolu;
    }

    // UTF-8 .txt dosyasini okur, OgrenciEleman.satirdanOlustur ile nesneye cevirip depoya yukler
    public int dosyadanYukle(BagliListeOgrenci depo) throws IOException {
        File dosya = new File(dosyaYolu);
        if (!dosya.exists()) {
            depo.temizle();
            dosyayaKaydet(depo);
            return 0;
        }

        // Okuma sirasinda hata olursa bellekteki mevcut liste silinmesin diye once gecici listede toplanir
        ArrayList<OgrenciEleman> okunanlar = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                OgrenciEleman ogrenci = OgrenciEleman.satirdanOlustur(satir);
                if (ogrenci != null) {
                    okunanlar.add(ogrenci);
                }
            }
        }

        depo.temizle();
        for (OgrenciEleman ogrenci : okunanlar) {
            depo.ekle(ogrenci);
        }
        return depo.getElemanSayisi();
    }

    // Depodaki tum ogrencileri dosyaSatirinaCevir ile UTF-8 olarak .txt dosyasina yazar
    public void dosyayaKaydet(BagliListeOgrenci depo) throws IOException {
        File dosya = new File(dosyaYolu);
        File ustKlasor = dosya.getParentFile();
        if (ustKlasor != null && !ustKlasor.exists()) {
            ustKlasor.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dosya), StandardCharsets.UTF_8))) {
            for (OgrenciEleman ogrenci : depo.getListe()) {
                writer.write(ogrenci.dosyaSatirinaCevir());
                writer.newLine();
            }
        }
    }
}