package per.example.kisilerapplication_ornek.retrofit;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

import per.example.kisilerapplication_ornek.Kisiler;

public class KisilerCevap {
    @SerializedName("kisiler")
    @Expose
    private List<Kisiler> kisiler;
    @SerializedName("success")
    @Expose
    private Integer success;

    public KisilerCevap() {
    }

    public KisilerCevap(List<Kisiler> kisiler, Integer success) {
        super();
        this.kisiler = kisiler;
        this.success = success;
    }

    public List<Kisiler> getKisiler() {
        return kisiler;
    }

    public void setKisiler(List<Kisiler> kisiler) {
        this.kisiler = kisiler;
    }

    public Integer getSuccess() {
        return success;
    }

    public void setSuccess(Integer success) {
        this.success = success;
    }
}