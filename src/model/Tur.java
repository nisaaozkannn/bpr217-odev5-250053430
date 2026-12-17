package model;

public enum Tur {
    ROMAN,
    BILIM,
    TARIH,
    KISISEL_GELISIM,
    DIGER;

    private final String gorunenAd;

    Tur(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }
}
