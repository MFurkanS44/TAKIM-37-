package arayuzVeDosyaPkg;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import veriDepolamaPkg.BagliListeOgrenci;
import veriDepolamaPkg.OgrenciEleman;
import veriDepolamaPkg.Paket1Kontrol;

public class OgrenciArayuz extends JFrame {

    private final BagliListeOgrenci depo;
    private final DosyaYonetici dosyaYonetici;
    private final DefaultTableModel tabloModeli;
    private final JTable ogrenciTablosu;

    private final JTextField txtAra;
    private final JTextField txtOkulNo;
    private final JTextField txtAd;
    private final JTextField txtSoyad;
    private final JComboBox<String> cmbBolum;
    private final JComboBox<String> cmbSinif;
    private final JTextField txtGano;
    private final JTextField txtCeza;
    private final JComboBox<String> cmbDurum;
    private final JButton btnGeriAl;
    private final JLabel lblBilgi;

    private String seciliEskiNo = null;

    public OgrenciArayuz() {
        super("Öğrenci Yönetim Sistemi");
        this.depo = new BagliListeOgrenci();
        this.dosyaYonetici = new DosyaYonetici();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 650);
        setMinimumSize(new java.awt.Dimension(900, 560));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // 1. Ust Panel: HashMap ile O(1) arama ve dosyadan yenileme
        JPanel ustPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        ustPanel.setBorder(BorderFactory.createTitledBorder("Arama ve Dosya İşlemleri"));
        txtAra = new JTextField(16);
        JButton btnAra = new JButton("Okul No Ara");
        JButton btnTumunuGoster = new JButton("Tümünü Göster");
        JButton btnYenile = new JButton("Dosyadan Yenile");
        ustPanel.add(new JLabel("Okul No:"));
        ustPanel.add(txtAra);
        ustPanel.add(btnAra);
        ustPanel.add(btnTumunuGoster);
        ustPanel.add(btnYenile);
        add(ustPanel, BorderLayout.NORTH);

        // 2. Orta Panel: Ogrenci tablosu (JTable)
        String[] sutunlar = {"Okul No", "Ad", "Soyad", "Bölüm", "Sınıf", "GANO", "Ceza", "Durum"};
        tabloModeli = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ogrenciTablosu = new JTable(tabloModeli);
        ogrenciTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ogrenciTablosu.setRowHeight(24);
        JScrollPane kaydirmaPaneli = new JScrollPane(ogrenciTablosu);
        kaydirmaPaneli.setBorder(BorderFactory.createTitledBorder("Öğrenci Listesi"));
        add(kaydirmaPaneli, BorderLayout.CENTER);

        // 3. Alt Panel: Form alanlari, islem butonlari ve durum cubugu
        JPanel altPanel = new JPanel(new BorderLayout(6, 6));
        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Öğrenci Bilgileri"));

        txtOkulNo = new JTextField();
        txtAd = new JTextField();
        txtSoyad = new JTextField();
        cmbBolum = new JComboBox<>(Paket1Kontrol.VARSAYILAN_BOLUMLER);
        cmbBolum.setEditable(true);
        cmbSinif = new JComboBox<>(new String[]{"1", "2", "3", "4"});
        txtGano = new JTextField();
        txtCeza = new JTextField("0");
        cmbDurum = new JComboBox<>(new String[]{
                "Aktif", "Pasif", "Donduruldu", "Mezun",
                "1 Hafta Uzaklaştırma", "Okuldan Atıldı"
        });

        formPanel.add(alanKutusuOlustur("Okul No", txtOkulNo));
        formPanel.add(alanKutusuOlustur("Ad", txtAd));
        formPanel.add(alanKutusuOlustur("Soyad", txtSoyad));
        formPanel.add(alanKutusuOlustur("Bölüm", cmbBolum));
        formPanel.add(alanKutusuOlustur("Sınıf", cmbSinif));
        formPanel.add(alanKutusuOlustur("GANO (0.00 - 4.00)", txtGano));
        formPanel.add(alanKutusuOlustur("Ceza Sayısı", txtCeza));
        formPanel.add(alanKutusuOlustur("Durum (3 ceza: uzaklaştırma, 5: atılma)", cmbDurum));

        JPanel butonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        JButton btnEkle = new JButton("Ekle");
        JButton btnGuncelle = new JButton("Güncelle");
        JButton btnSil = new JButton("Sil");
        btnGeriAl = new JButton("Geri Al (0)");
        btnGeriAl.setEnabled(false);
        JButton btnTemizle = new JButton("Formu Temizle");

        butonPanel.add(btnEkle);
        butonPanel.add(btnGuncelle);
        butonPanel.add(btnSil);
        butonPanel.add(btnGeriAl);
        butonPanel.add(btnTemizle);

        lblBilgi = new JLabel("Hazır.");
        lblBilgi.setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));

        altPanel.add(formPanel, BorderLayout.NORTH);
        altPanel.add(butonPanel, BorderLayout.CENTER);
        altPanel.add(lblBilgi, BorderLayout.SOUTH);
        add(altPanel, BorderLayout.SOUTH);

        // Olay dinleyicileri
        btnAra.addActionListener(e -> araOgrenci());
        txtAra.addActionListener(e -> araOgrenci());
        btnTumunuGoster.addActionListener(e -> {
            txtAra.setText("");
            tabloyuYenile(depo.getListe());
            durumGuncelle("Tüm kayıtlar listelendi.");
        });
        btnYenile.addActionListener(e -> dosyadanYukleVeYenile());
        btnEkle.addActionListener(e -> ekleOgrenci());
        btnGuncelle.addActionListener(e -> guncelleOgrenci());
        btnSil.addActionListener(e -> silOgrenci());
        btnGeriAl.addActionListener(e -> geriAlOgrenci());
        btnTemizle.addActionListener(e -> {
            formuTemizle();
            durumGuncelle("Form temizlendi.");
        });

        ogrenciTablosu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seciliSatiriFormaAktar();
            }
        });

        // Acilista ogrenciler.txt icindeki kayitlari yukle
        dosyadanYukleVeYenile();
    }

    private JPanel alanKutusuOlustur(String etiket, javax.swing.JComponent bilesen) {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.add(new JLabel(etiket), BorderLayout.NORTH);
        panel.add(bilesen, BorderLayout.CENTER);
        return panel;
    }

    private String secilenBolumMetni() {
        Object deger = cmbBolum.getEditor().getItem();
        return (deger == null) ? "" : deger.toString().trim();
    }

    private void tabloyuYenile(ArrayList<OgrenciEleman> kayitlar) {
        tabloModeli.setRowCount(0);
        for (OgrenciEleman o : kayitlar) {
            tabloModeli.addRow(new Object[]{
                    o.getOkulNo(),
                    o.getAd(),
                    o.getSoyad(),
                    o.getBolum(),
                    o.getSinif(),
                    String.format(Locale.US, "%.2f", o.getGano()),
                    o.getCezaSayisi(),
                    o.getDurum()
            });
        }
        geriAlButonunuGuncelle();
    }

    private void geriAlButonunuGuncelle() {
        int sayi = depo.getSilinenSayisi();
        btnGeriAl.setText("Geri Al (" + sayi + ")");
        btnGeriAl.setEnabled(sayi > 0);
    }

    private void durumGuncelle(String mesaj) {
        lblBilgi.setText("Toplam Kayıt: " + depo.getElemanSayisi()
                + " | Geri Alınabilir (Stack): " + depo.getSilinenSayisi()
                + " | " + mesaj);
        geriAlButonunuGuncelle();
    }

    private void seciliSatiriFormaAktar() {
        int satir = ogrenciTablosu.getSelectedRow();
        if (satir < 0) {
            return;
        }
        seciliEskiNo = String.valueOf(tabloModeli.getValueAt(satir, 0));
        txtOkulNo.setText(seciliEskiNo);
        txtAd.setText(String.valueOf(tabloModeli.getValueAt(satir, 1)));
        txtSoyad.setText(String.valueOf(tabloModeli.getValueAt(satir, 2)));
        cmbBolum.setSelectedItem(String.valueOf(tabloModeli.getValueAt(satir, 3)));
        cmbSinif.setSelectedItem(String.valueOf(tabloModeli.getValueAt(satir, 4)));
        txtGano.setText(String.valueOf(tabloModeli.getValueAt(satir, 5)));
        txtCeza.setText(String.valueOf(tabloModeli.getValueAt(satir, 6)));
        cmbDurum.setSelectedItem(String.valueOf(tabloModeli.getValueAt(satir, 7)));
    }

    private void formuTemizle() {
        txtOkulNo.setText("");
        txtAd.setText("");
        txtSoyad.setText("");
        cmbBolum.setSelectedIndex(0);
        cmbSinif.setSelectedIndex(0);
        txtGano.setText("");
        txtCeza.setText("0");
        cmbDurum.setSelectedIndex(0);
        ogrenciTablosu.clearSelection();
        seciliEskiNo = null;
    }

    private void dosyadanYukleVeYenile() {
        try {
            int adet = dosyaYonetici.dosyadanYukle(depo);
            tabloyuYenile(depo.getListe());
            durumGuncelle(dosyaYonetici.getDosyaYolu() + " dosyasından " + adet + " kayıt yüklendi.");
        } catch (IOException ex) {
            tabloyuYenile(depo.getListe());
            JOptionPane.showMessageDialog(this,
                    "Dosya okunurken hata oluştu:\n" + ex.getMessage(),
                    "Dosya Hatası", JOptionPane.ERROR_MESSAGE);
            durumGuncelle("Dosya okunamadı.");
        }
    }

    private void dosyayaKaydetVeYenile(String basariMesaji) {
        tabloyuYenile(depo.getListe());
        try {
            dosyaYonetici.dosyayaKaydet(depo);
            durumGuncelle(basariMesaji);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Değişiklik bellekte yapıldı ancak dosyaya yazılamadı:\n" + ex.getMessage(),
                    "Dosya Kayıt Hatası", JOptionPane.ERROR_MESSAGE);
            durumGuncelle("Dosyaya kaydetme hatası!");
        }
    }

    private void ekleOgrenci() {
        String okulNo = txtOkulNo.getText();
        String ad = txtAd.getText();
        String soyad = txtSoyad.getText();
        String bolum = secilenBolumMetni();
        String sinifMetin = String.valueOf(cmbSinif.getSelectedItem());
        String ganoMetin = txtGano.getText();
        String cezaMetin = txtCeza.getText();
        String durum = String.valueOf(cmbDurum.getSelectedItem());

        String hata = Paket1Kontrol.yeniOgrenciKontrol(
                okulNo, ad, soyad, bolum, sinifMetin, ganoMetin, cezaMetin, depo);
        if (hata != null) {
            JOptionPane.showMessageDialog(this, hata, "Doğrulama Hatası", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer sinif = Paket1Kontrol.tamSayiMetindenCevir(sinifMetin);
        Double gano = Paket1Kontrol.ganoMetindenCevir(ganoMetin);
        Integer ceza = Paket1Kontrol.tamSayiMetindenCevir(cezaMetin);
        if (sinif == null || gano == null || ceza == null) {
            return;
        }

        OgrenciEleman yeni = new OgrenciEleman(okulNo, ad, soyad, bolum, sinif, gano, ceza, durum);
        depo.ekle(yeni);
        dosyayaKaydetVeYenile(yeni.getAd() + " " + yeni.getSoyad() + " eklendi ve kaydedildi.");
        formuTemizle();
    }

    private void guncelleOgrenci() {
        if (seciliEskiNo == null || seciliEskiNo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Lütfen önce tablodan güncellenecek öğrenciyi seçin.",
                    "Seçim Gerekli", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String yeniNo = txtOkulNo.getText();
        String ad = txtAd.getText();
        String soyad = txtSoyad.getText();
        String bolum = secilenBolumMetni();
        String sinifMetin = String.valueOf(cmbSinif.getSelectedItem());
        String ganoMetin = txtGano.getText();
        String cezaMetin = txtCeza.getText();
        String durum = String.valueOf(cmbDurum.getSelectedItem());

        String hata = Paket1Kontrol.guncellemeKontrol(
                seciliEskiNo, yeniNo, ad, soyad, bolum, sinifMetin, ganoMetin, cezaMetin, depo);
        if (hata != null) {
            JOptionPane.showMessageDialog(this, hata, "Doğrulama Hatası", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer sinif = Paket1Kontrol.tamSayiMetindenCevir(sinifMetin);
        Double gano = Paket1Kontrol.ganoMetindenCevir(ganoMetin);
        Integer ceza = Paket1Kontrol.tamSayiMetindenCevir(cezaMetin);
        if (sinif == null || gano == null || ceza == null) {
            return;
        }

        boolean guncellendi = depo.guncelle(seciliEskiNo, yeniNo, ad, soyad, bolum, sinif, gano, ceza, durum);
        if (guncellendi) {
            OgrenciEleman guncel = depo.okulNoIleBul(yeniNo);
            String durumBilgi = (guncel != null) ? " (Durum: " + guncel.getDurum() + ")" : "";
            dosyayaKaydetVeYenile("Kayıt güncellendi" + durumBilgi + " ve dosyaya kaydedildi.");
            formuTemizle();
        } else {
            JOptionPane.showMessageDialog(this, "Kayıt güncellenemedi.", "Hata",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void silOgrenci() {
        String hedefNo = null;
        int satir = ogrenciTablosu.getSelectedRow();
        if (satir >= 0) {
            hedefNo = String.valueOf(tabloModeli.getValueAt(satir, 0));
        } else if (seciliEskiNo != null && !seciliEskiNo.isEmpty()) {
            hedefNo = seciliEskiNo;
        }

        if (hedefNo == null) {
            JOptionPane.showMessageDialog(this,
                    "Lütfen önce tablodan silinecek öğrenciyi seçin.",
                    "Seçim Gerekli", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int onay = JOptionPane.showConfirmDialog(this,
                hedefNo + " numaralı öğrenci silinsin mi?",
                "Silme Onayı", JOptionPane.YES_NO_OPTION);
        if (onay != JOptionPane.YES_OPTION) {
            return;
        }

        OgrenciEleman silinen = depo.sil(hedefNo);
        if (silinen != null) {
            dosyayaKaydetVeYenile(silinen.getAd() + " " + silinen.getSoyad()
                    + " silindi (Geri Al ile döndürülebilir).");
            formuTemizle();
        } else {
            JOptionPane.showMessageDialog(this, "Öğrenci bulunamadı.", "Hata",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void geriAlOgrenci() {
        OgrenciEleman geriAlinan = depo.sonSilineniGeriAl();
        if (geriAlinan == null) {
            JOptionPane.showMessageDialog(this,
                    "Geri alınacak silinmiş kayıt yok.",
                    "Bilgi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        dosyayaKaydetVeYenile(geriAlinan.getAd() + " " + geriAlinan.getSoyad()
                + " Stack'ten geri yüklendi ve kaydedildi.");
    }

    private void araOgrenci() {
        String aranan = txtAra.getText().trim();
        if (aranan.isEmpty()) {
            tabloyuYenile(depo.getListe());
            durumGuncelle("Tüm kayıtlar listelendi.");
            return;
        }

        OgrenciEleman bulunan = depo.okulNoIleBul(aranan);
        if (bulunan != null) {
            tabloyuYenile(new ArrayList<>(Collections.singletonList(bulunan)));
            ogrenciTablosu.setRowSelectionInterval(0, 0);
            durumGuncelle("HashMap araması: " + aranan + " bulundu.");
        } else {
            tabloyuYenile(new ArrayList<>());
            durumGuncelle("HashMap araması: " + aranan + " bulunamadı.");
            JOptionPane.showMessageDialog(this,
                    aranan + " numaralı öğrenci bulunamadı.",
                    "Arama Sonucu", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Varsayilan Swing gorunumu kullanilir
        }
        SwingUtilities.invokeLater(() -> new OgrenciArayuz().setVisible(true));
    }
}