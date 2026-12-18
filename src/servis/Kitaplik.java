package servis;

import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class Kitaplik {
    private final List<Kitap> kitaplar;
    private final List<OkumaOturumu> oturumlar;

    public Kitaplik(List<Kitap> kitaplar, List<OkumaOturumu> oturumlar) {
        this.kitaplar = new ArrayList<>(kitaplar);
        this.oturumlar = new ArrayList<>(oturumlar);
    }

    public List<Kitap> getKitaplar() {
        return kitaplar;
    }

    public List<OkumaOturumu> getOturumlar() {
        return oturumlar;
    }

    public void kitapEkle(Kitap kitap) {
        for (Kitap mevcut : kitaplar) {
            if (mevcut.getKitapkodu().equals(kitap.getKitapkodu())) {
                throw new IllegalArgumentException("Bu kitap kodu zaten kayitli: " + kitap.getKitapkodu());
            }
        }
        kitaplar.add(kitap);
    }

    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar) {
            if (kosul.test(kitap)) {
                sonuc.add(kitap);
            }
        }
        return sonuc;
    }

    public List<Kitap> sirala(Comparator<Kitap> siralama) {
        List<Kitap> kopya = new ArrayList<>(kitaplar);
        kopya.sort(siralama);
        return kopya;
    }

    public void oturumEkle(String kitapkodu, LocalDate tarih, int okunanSayfa) {
        Kitap hedefKitap = kitapBul(kitapkodu);
        if (hedefKitap == null) {
            throw new IllegalArgumentException("Kitap bulunamadi: " + kitapkodu);
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException;
        }
        if (hedefKitap.getDurum() == OkumaDurumu.BITTI) {
            throw new IllegalArgumentException;
        }

        int mevcutToplam = 0;
        for (OkumaOturumu oturum : oturumlar) {
            if (oturum.kitapkodu().equals(kitapkodu)) {
                mevcutToplam += oturum.okunanSayfa();
            }
        }

        int yeniToplam = mevcutToplam + okunanSayfa;
        if (yeniToplam > hedefKitap.getSayfaSayisi()) {
            throw new IllegalArgumentException("Toplam okunan sayfa kitabın sayfa sayisini asamaz");
        }

        OkumaOturumu yeniOturum = new OkumaOturumu(kitapkodu, tarih, okunanSayfa);
        oturumlar.add(yeniOturum);

        if (yeniToplam == hedefKitap.getSayfaSayisi()) {
            hedefKitap.setDurum(OkumaDurumu.BITTI);
        } else if (hedefKitap.getDurum() == OkumaDurumu.OKUNACAK) {
            hedefKitap.setDurum(OkumaDurumu.OKUNUYOR);
        }
    }

    public void kitapSil(String kitapkodu) {
        boolean silindi = kitaplar.removeIf(kitap -> kitap.getKitapkodu().equals(kitapkodu));
        if (!silindi) {
            throw new IllegalArgumentException("Silinecek kitap bulunamadi: " + kitapkodu);
        }
        oturumlar.removeIf(oturum -> oturum.kitapkodu().equals(kitapkodu));
    }

    public Map<Tur, Integer> turBazindaOkunanSayfa() {
        Map<Tur, Integer> sonuc = new EnumMap<>(Tur.class);
        for (OkumaOturumu oturum : oturumlar) {
            Kitap kitap = kitapBul(oturum.kitapkodu());
            if (kitap != null) {
                sonuc.merge(kitap.getTur(), oturum.okunanSayfa(), Integer::sum);
            }
        }
        return sonuc;
    }

    public Map<String, List<OkumaOturumu>> kitapBazindaOturumlar() {
        Map<String, List<OkumaOturumu>> gruplar = new HashMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            gruplar.computeIfAbsent(oturum.kitapkodu(), kod -> new ArrayList<>()).add(oturum);
        }
        return gruplar;
    }

    public void puanVer(String kitapkodu, int puan) {
        Kitap hedefKitap = kitapBul(kitapkodu);
        if (hedefKitap == null) {
            throw new IllegalArgumentException("Kitap bulunamadi: " + kitapkodu);
        }
        hedefKitap.setPuan(puan);
    }

    private Kitap kitapBul(String kitapkodu) {
        for (Kitap kitap : kitaplar) {
            if (kitap.getKitapkodu().equals(kitapkodu)) {
                return kitap;
            }
        }
        return null;
    }
}
