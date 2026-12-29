package per.example.kisilerapplication_ornek.retrofit;

public class ApiUtils {
    /**
     * Retrofit kurulum aşaması parçası.
     * ApiUtils, BaseURL ile web servis arasında bağlantıyı sağlayıp KategorilerInterface sınıfının alındığı sınıftır.
     * BaseURL olarak yazılacak link, mutlaka çalışan web servisin ana linki olmalı.
     **/

    public static final String baseURL = "https://restfuldb.onatsomer.com";

    public static KisilerInterface getKisilerInterface(){
        return RetrofitClient.getClient(baseURL).create(KisilerInterface.class);
    }
}