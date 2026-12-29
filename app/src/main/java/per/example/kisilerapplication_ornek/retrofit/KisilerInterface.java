package per.example.kisilerapplication_ornek.retrofit;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface KisilerInterface {
    /**
     * Web servis ana linkinin devamının yazıldığı ve web servislerin Retrofit2 ile projeye dahil edildiği interface sınıfıdır.
     * Projeye Retrofit2 kurulum aşamasının adımı.
     */

    @GET("/kisiler/tum_kisiler.php")
    Call<KisilerCevap> allPeopleList();

    @POST("/kisiler/tum_kisiler_arama.php")
    @FormUrlEncoded
    Call<KisilerCevap> searchPeople(@Field("kisi_ad") String kisi_Ad);

    @POST("/kisiler/insert_kisiler.php")
    @FormUrlEncoded
    Call<CrudCevap> insertPeople(@Field("kisi_ad") String kisi_Ad, @Field("kisi_tel") String kisi_Tel);

    @POST("/kisiler/update_kisiler.php")
    @FormUrlEncoded
    Call<CrudCevap> updatePeople(@Field("kisi_id") int kisi_ID, @Field("kisi_ad") String kisi_Ad, @Field("kisi_tel") String kisi_Tel);

    @POST("/kisiler/delete_kisiler.php")
    @FormUrlEncoded
    Call<CrudCevap> deletePeople(@Field("kisi_id") int kisi_ID);
}