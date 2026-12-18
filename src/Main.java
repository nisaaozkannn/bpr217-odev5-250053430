import depo.CsvKitapDeposu;
import depo.KitapDeposu;
import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;
import servis.Kitaplik;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("BPR217 Ödev 5 | Hayriye Nisa Özkan | 250053430");

        KitapDeposu depo = new CsvKitapDeposu();
        Kitaplik kitaplik;
        try {
            List<Kitap> yuklenenKitaplar = depo.kitaplariYukle();
            List<OkumaOturumu> yuklenenOturumlar = depo.oturumlariYukle();
            kitaplik = new Kitaplik(yuklenenKitaplar, yuklenenOturumlar);
        } catch (IOException e) {
            System.out.println("Veriler yuklenirken hata olustu: " + e.getMessage());
            kitaplik = new Kitaplik(List.of(), List.of());
        }

        Scanner scanner = new Scanner(System.in);
        boolean calisiyor = true;

        while (calisiyor) {
            System.out.println("\n--- OKUMA GUNLUGU MENUSU ---");
            System.out.println("1) Kitap ekle");
            System.out.println("2) Kitaplari listele");
            System.out.println("3) Kitaplari filtrele");
            System.out.println("4) Okuma oturumu ekle");
            System.out.println("5) Puan ver");
            System.out.println("6) Istatistikler");
            System.out.println("7) Kitap sil");
            System.out.println("8) Kaydet");
            System.out.println("0) Kaydet ve cik");
            System.out.print("Seciminiz: ");

            String secim = scanner.nextLine().trim();

            try {
                switch (secim) {
                    case "1" -> kitapEkleMenusu(scanner, kitaplik);
                    case "2" -> listeleAltMenusu(scanner, kitaplik);
                    case "3" -> filtreleAltMenusu(scanner, kitaplik);
                    case "4" -> oturumEkleMenusu(scanner, kitaplik);
                    case "5" -> puanVerMenusu(scanner, kitaplik);
                    case "6" -> istatistikleriYazdir(kitaplik);
                    case "7" -> kitapSilMenusu(scanner, kitaplik);
                    case "8" -> verileriKaydet(depo, kitaplik);
                    case "0" -> {
                        verileriKaydet(depo, kitaplik);
                        calisiyor = false;
                    }
                    default -> System.out.println;
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Hata: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void kitapEkleMenusu(Scanner scanner, Kitaplik kitaplik) {
        System.out.print("Kitap kodu (KT-007): ");
        String kod = scanner.nextLine().trim();

        System.out.print("Baslik: ");
        String baslik = scanner.nextLine();

        System.out.print("Yazar: ");
        String yazar = scanner.nextLine();

        Tur tur = turSec(scanner);

        System.out.print("Sayfa sayisi (1-3000): ");
        int sayfa = Integer.parseInt(scanner.nextLine().trim());

        Kitap yeniKitap = new Kitap(kod, baslik, yazar, tur, sayfa);
        kitaplik.kitapEkle(yeniKitap);
        System.out.println("Kitap eklendi.");
    }

    private static void listeleAltMenusu(Scanner scanner, Kitaplik kitaplik) {
        System.out.println("1) Basliga gore");
        System.out.println("2) Once ture sonra basliga gore");
        System.out.println("3) Sayfa sayisina gore buyukten kucuge");
        System.out.print("Siralama secimi: ");
        String secim = scanner.nextLine().trim();

        List<Kitap> sirali;
        switch (secim) {
            case "1" -> sirali = kitaplik.sirala(Comparator.comparing(Kitap::getBaslik));
            case "2" -> sirali = kitaplik.sirala(Comparator.comparing(Kitap::getTur).thenComparing(Kitap::getBaslik));
            case "3" -> sirali = kitaplik.sirala(Comparator.comparingInt(Kitap::getSayfaSayisi).reversed());
            default -> {
                System.out.println;
                return;
            }
        }

        kitaplariEkranaYazdir(sirali);
    }

    private static void filtreleAltMenusu(Scanner scanner, Kitaplik kitaplik) {
        System.out.println("1) Bitenler");
        System.out.println("2) 300 sayfadan uzunlar");
        System.out.println("3) Secilen turdekiler");
        System.out.println("4) Yazar adinda aranan metin gecenler");
        System.out.print("Filtre secimi: ");
        String secim = scanner.nextLine().trim();

        List<Kitap> sonuc;
        switch (secim) {
            case "1" -> sonuc = kitaplik.filtrele(kitap -> kitap.getDurum() == OkumaDurumu.BITTI);
            case "2" -> sonuc = kitaplik.filtrele(kitap -> kitap.getSayfaSayisi() > 300);
            case "3" -> {
                Tur secilenTur = turSec(scanner);
                sonuc = kitaplik.filtrele(kitap -> kitap.getTur() == secilenTur);
            }
            case "4" -> {
                System.out.print("Aranacak yazar metni: ");
                String aranan = scanner.nextLine().trim().toLowerCase();
                sonuc = kitaplik.filtrele(kitap -> kitap.getYazar().toLowerCase().contains(aranan));
            }
            default -> {
                System.out.println;
                return;
            }
        }

        kitaplariEkranaYazdir(sonuc);
    }

    private static void oturumEkleMenusu(Scanner scanner, Kitaplik kitaplik) {
        System.out.print("Kitap kodu: ");
        String kod = scanner.nextLine().trim();

        System.out.print("Tarih (yyyy-aa-gg, bos birakilirsa bugun): ");
        String tarihMetni = scanner.nextLine().trim();
        LocalDate tarih;
        if (tarihMetni.isEmpty()) {
            tarih = LocalDate.now();
        } else {
            try {
                tarih = LocalDate.parse(tarihMetni);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException;
            }
        }

        System.out.print("Okunan sayfa sayisi: ");
        int sayfa = Integer.parseInt(scanner.nextLine().trim());

        kitaplik.oturumEkle(kod, tarih, sayfa);
        System.out.println;
    }

    private static void puanVerMenusu(Scanner scanner, Kitaplik kitaplik) {
        System.out.print("Kitap kodu: ");
        String kod = scanner.nextLine().trim();

        System.out.print("Puan (1-5): ");
        int puan = Integer.parseInt(scanner.nextLine().trim());

        kitaplik.puanVer(kod, puan);
        System.out.println("Puan kaydedildi.");
    }

    private static void istatistikleriYazdir(Kitaplik kitaplik) {
        List<Kitap> kitaplar = kitaplik.getKitaplar();
        System.out.println("Toplam kitap sayisi: " + kitaplar.size());

        Map<OkumaDurumu, Integer> durumSayilari = new EnumMap<>(OkumaDurumu.class);
        for (OkumaDurumu durum : OkumaDurumu.values()) {
            durumSayilari.put(durum, 0);
        }
        for (Kitap kitap : kitaplar) {
            durumSayilari.merge(kitap.getDurum(), 1, Integer::sum);
        }
        System.out.println("Duruma gore kitap sayilari:");
        durumSayilari.forEach((durum, sayi) -> System.out.println("  " + durum + ": " + sayi));

        Map<Tur, Integer> turSayfalari = kitaplik.turBazindaOkunanSayfa();
        System.out.println;
        if (turSayfalari.isEmpty()) {
            System.out.println;
        } else {
            turSayfalari.forEach((tur, sayfa) -> System.out.println("  " + tur.getGorunenAd() + ": " + sayfa));
        }

        Map<String, List<OkumaOturumu>> oturumGruplari = kitaplik.kitapBazindaOturumlar();
        if (oturumGruplari.isEmpty()) {
            System.out.println;
        } else {
            String enCokKod = null;
            int enCokSayfa = -1;
            for (Map.Entry<String, List<OkumaOturumu>> entry : oturumGruplari.entrySet()) {
                int toplam = 0;
                for (OkumaOturumu oturum : entry.getValue()) {
                    toplam += oturum.okunanSayfa();
                }
                if (toplam > enCokSayfa) {
                    enCokSayfa = toplam;
                    enCokKod = entry.getKey();
                }
            }
            System.out.println("Oturumlarda en cok sayfa okunan kitap: " + enCokKod + " (" + enCokSayfa + " sayfa)");
        }

        int puanliKitapSayisi = 0;
        int puanToplami = 0;
        for (Kitap kitap : kitaplar) {
            if (kitap.getDurum() == OkumaDurumu.BITTI && kitap.getPuan() > 0) {
                puanliKitapSayisi++;
                puanToplami += kitap.getPuan();
            }
        }
        if (puanliKitapSayisi == 0) {
            System.out.println;
        } else {
            double ortalama = (double) puanToplami / puanliKitapSayisi;
            System.out.printf;
        }
    }

    private static void kitapSilMenusu(Scanner scanner, Kitaplik kitaplik) {
        System.out.print("Silinecek kitap kodu: ");
        String kod = scanner.nextLine().trim();
        kitaplik.kitapSil(kod);
        System.out.println;
    }

    private static void verileriKaydet(KitapDeposu depo, Kitaplik kitaplik) {
        try {
            depo.kitaplariKaydet(kitaplik.getKitaplar());
            depo.oturumlariKaydet(kitaplik.getOturumlar());
            System.out.println("Veriler kaydedildi.");
        } catch (IOException e) {
            System.out.println("Kaydetme sirasinda hata olustu: " + e.getMessage());
        }
    }

    private static Tur turSec(Scanner scanner) {
        Tur[] turler = Tur.values();
        for (int i = 0; i < turler.length; i++) {
            System.out.println((i + 1) + ") " + turler[i].name() + " (" + turler[i].getGorunenAd() + ")");
        }
        System.out.print("Tur secimi: ");
        int secim = Integer.parseInt(scanner.nextLine().trim());
        if (secim < 1 || secim > turler.length) {
            throw new IllegalArgumentException;
        }
        return turler[secim - 1];
    }

    private static void kitaplariEkranaYazdir(List<Kitap> liste) {
        if (liste.isEmpty()) {
            System.out.println("Gosterilecek kitap bulunamadi.");
            return;
        }
        liste.forEach(kitap -> System.out.println(
                kitap.getKitapkodu() + " | " +
                        kitap.getBaslik() + " | " +
                        kitap.getYazar() + " | " +
                        kitap.getTur().getGorunenAd() + " | " +
                        kitap.getSayfaSayisi() + " sf | " +
                        kitap.getDurum() + " | Puan: " + kitap.getPuan()
        ));
    }
}
