package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record OkumaOturumu(String kitapkodu, LocalDate tarih, int okunanSayfa) {

    public OkumaOturumu {
        if (kitapkodu == null || !kitapkodu.matches("KT-\\d{3}")) {
            throw new IllegalArgumentException;
        }
        if (tarih == null) {
            throw new IllegalArgumentException;
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException;
        }
    }

    public String csvSatirinaCevir() {
        return kitapkodu + ";" + tarih + ";" + okunanSayfa;
    }

    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException;
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 3) {
            throw new IllegalArgumentException;
        }

        String kod = parcalar[0].trim();
        LocalDate tarih;
        try {
            tarih = LocalDate.parse(parcalar[1].trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException;
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(parcalar[2].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException;
        }

        return new OkumaOturumu(kod, tarih, sayfa);
    }
}
