package model;

public class Kitap {
    private final String kitapkodu;
    private final String baslik;
    private final String yazar;
    private final Tur tur;
    private final int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    public Kitap(String kitapkodu, String baslik, String yazar, Tur tur, int sayfaSayisi) {
        this(kitapkodu, baslik, yazar, tur, sayfaSayisi, OkumaDurumu.OKUNACAK, 0);
    }

    public Kitap(String kitapkodu, String baslik, String yazar, Tur tur, int sayfaSayisi, OkumaDurumu durum, int puan) {
        if (kitapkodu == null || !kitapkodu.matches("KT-\\d{3}")) {
            throw new IllegalArgumentException;
        }
        if (baslik == null || baslik.isBlank() || baslik.contains(";")) {
            throw new IllegalArgumentException;
        }
        if (yazar == null || yazar.isBlank() || yazar.contains(";")) {
            throw new IllegalArgumentException;
        }
        if (tur == null) {
            throw new IllegalArgumentException;
        }
        if (sayfaSayisi < 1 || sayfaSayisi > 3000) {
            throw new IllegalArgumentException;
        }
        if (durum == null) {
            throw new IllegalArgumentException;
        }
        if (puan == 0) {
            // Puan verilmemis
        } else if (puan >= 1 && puan <= 5 && durum == OkumaDurumu.BITTI) {
            // Gecerli puan
        } else {
            throw new IllegalArgumentException;
        }

        this.kitapkodu = kitapkodu;
        this.baslik = baslik.trim();
        this.yazar = yazar.trim();
        this.tur = tur;
        this.sayfaSayisi = sayfaSayisi;
        this.durum = durum;
        this.puan = puan;
    }

    public String getKitapkodu() {
        return kitapkodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public String getYazar() {
        return yazar;
    }

    public Tur getTur() {
        return tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public int getPuan() {
        return puan;
    }

    public void setDurum(OkumaDurumu durum) {
        if (durum == null) {
            throw new IllegalArgumentException;
        }
        this.durum = durum;
    }

    public void setPuan(int puan) {
        if (durum != OkumaDurumu.BITTI || puan < 1 || puan > 5) {
            throw new IllegalStateException;
        }
        this.puan = puan;
    }

    public String csvSatirinaCevir() {
        return kitapkodu + ";" + baslik + ";" + yazar + ";" + tur.name() + ";" + sayfaSayisi + ";" + durum.name() + ";" + puan;
    }

    public static Kitap csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException;
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 7) {
            throw new IllegalArgumentException;
        }

        String kod = parcalar[0].trim();
        String baslik = parcalar[1].trim();
        String yazar = parcalar[2].trim();
        String turMetni = parcalar[3].trim();
        String sayfaMetni = parcalar[4].trim();
        String durumMetni = parcalar[5].trim();
        String puanMetni = parcalar[6].trim();

        Tur tur;
        try {
            tur = Tur.valueOf(turMetni);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Bilinmeyen tur: " + turMetni);
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(sayfaMetni);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Sayfa sayisi sayi degil: " + sayfaMetni);
        }

        OkumaDurumu durum;
        try {
            durum = OkumaDurumu.valueOf(durumMetni);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Bilinmeyen durum: " + durumMetni);
        }

        int puan;
        try {
            puan = Integer.parseInt(puanMetni);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Puan sayi degil: " + puanMetni);
        }

        return new Kitap(kod, baslik, yazar, tur, sayfa, durum, puan);
    }
}
