package depo;

import model.Kitap;
import model.OkumaOturumu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvKitapDeposu implements KitapDeposu {
    private final Path kitapDosyasi = Path.of;
    private final Path oturumDosyasi = Path.of;

    @Override
    public void kitaplariKaydet(List<Kitap> kitaplar) throws IOException {
        Path klasor = kitapDosyasi.getParent();
        if (klasor != null) {
            Files.createDirectories(klasor);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(kitapDosyasi, StandardCharsets.UTF_8)) {
            writer.write;
            writer.newLine();
            for (Kitap kitap : kitaplar) {
                writer.write(kitap.csvSatirinaCevir());
                writer.newLine();
            }
        }
    }

    @Override
    public List<Kitap> kitaplariYukle() throws IOException {
        List<Kitap> kitaplar = new ArrayList<>();
        if (!Files.exists(kitapDosyasi)) {
            return kitaplar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        int satirNo = 0;

        try (BufferedReader reader = Files.newBufferedReader(kitapDosyasi, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                if (satirNo == 1) {
                    continue;
                }
                try {
                    Kitap kitap = Kitap.csvSatirindanOlustur(satir);
                    kitaplar.add(kitap);
                    yuklenen++;
                } catch (IllegalArgumentException e) {
                    atlanan++;
                    System.out.println("kitaplar.csv " + satirNo + ". satir atlandi: " + e.getMessage());
                }
            }
        }
        System.out.println("Kitap yukleme tamamlandi. Yuklenen: " + yuklenen + ", Atlanan: " + atlanan);
        return kitaplar;
    }

    @Override
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException {
        Path klasor = oturumDosyasi.getParent();
        if (klasor != null) {
            Files.createDirectories(klasor);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(oturumDosyasi, StandardCharsets.UTF_8)) {
            writer.write;
            writer.newLine();
            for (OkumaOturumu oturum : oturumlar) {
                writer.write(oturum.csvSatirinaCevir());
                writer.newLine();
            }
        }
    }

    @Override
    public List<OkumaOturumu> oturumlariYukle() throws IOException {
        List<OkumaOturumu> oturumlar = new ArrayList<>();
        if (!Files.exists(oturumDosyasi)) {
            return oturumlar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        int satirNo = 0;

        try (BufferedReader reader = Files.newBufferedReader(oturumDosyasi, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                if (satirNo == 1) {
                    continue;
                }
                try {
                    OkumaOturumu oturum = OkumaOturumu.csvSatirindanOlustur(satir);
                    oturumlar.add(oturum);
                    yuklenen++;
                } catch (IllegalArgumentException e) {
                    atlanan++;
                    System.out.println("oturumlar.csv " + satirNo + ". satir atlandi: " + e.getMessage());
                }
            }
        }
        System.out.println("Oturum yukleme tamamlandi. Yuklenen: " + yuklenen + ", Atlanan: " + atlanan);
        return oturumlar;
    }
}
