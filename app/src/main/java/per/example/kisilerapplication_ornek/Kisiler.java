package per.example.kisilerapplication_ornek;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class Kisiler implements Serializable {
    @SerializedName("kisi_id")
    @Expose
    private int kisiID;

    @SerializedName("kisi_ad")
    @Expose
    private String kisiAd;

    @SerializedName("kisi_tel")
    @Expose
    private String kisiTelefon;

    public Kisiler() {
    }

    public Kisiler(int kisiID, String kisiAd, String kisiTelefon) {
        this.kisiID = kisiID;
        this.kisiAd = kisiAd;
        this.kisiTelefon = kisiTelefon;
    }

    public int getKisiID() {
        return kisiID;
    }

    public void setKisiID(int kisiID) {
        this.kisiID = kisiID;
    }

    public String getKisiAd() {
        return kisiAd;
    }

    public void setKisiAd(String kisiAd) {
        this.kisiAd = kisiAd;
    }

    public String getKisiTelefon() {
        return kisiTelefon;
    }

    public void setKisiTelefon(String kisiTelefon) {
        this.kisiTelefon = kisiTelefon;
    }
}
