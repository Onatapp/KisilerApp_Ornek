package per.example.kisilerapplication_ornek;

import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import per.example.kisilerapplication_ornek.databinding.ActivityMainBinding;
import per.example.kisilerapplication_ornek.retrofit.ApiUtils;
import per.example.kisilerapplication_ornek.retrofit.CrudCevap;
import per.example.kisilerapplication_ornek.retrofit.KisilerCevap;
import per.example.kisilerapplication_ornek.retrofit.KisilerInterface;
import retrofit2.Call;
import retrofit2.Callback;

public class MainActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {
    private ArrayList<Kisiler> kisilerArrayList;
    private KisilerAdapter adapter;
    private ActivityMainBinding bind;
    private LayoutInflater inflater;
    private AlertDialog.Builder ad;
    private KisilerInterface kisiInterface;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bind = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(bind.getRoot());

        kisilerArrayList = new ArrayList<>();
        setSupportActionBar(bind.toolbar);
        bind.rv.setHasFixedSize(true);
        bind.rv.setLayoutManager(new LinearLayoutManager(this));

        listRetrofit();

        bind.fab.setOnClickListener(view -> {

            insertRetrofit();
        });
    }

    public void veriCekme() {

        bind.txtHata.setVisibility(View.INVISIBLE);
        try {
            adapter = new KisilerAdapter(this, kisilerArrayList, kisiInterface);
            bind.rv.setAdapter(adapter);

        } catch (NullPointerException e) {
            bind.txtHata.setVisibility(View.VISIBLE);
            Log.e("VERİ YÜKLEME HATASI", e.toString());
        }
    }

    void searchRetrofit(String word){

        kisiInterface = ApiUtils.getKisilerInterface();

        kisiInterface.searchPeople(word).enqueue(new Callback<KisilerCevap>() {
            @Override
            public void onResponse(Call<KisilerCevap> call, retrofit2.Response<KisilerCevap> response) {

                List<Kisiler> people = response.body().getKisiler();
                adapter = new KisilerAdapter(MainActivity.this, people, kisiInterface);
                bind.rv.setAdapter(adapter);
            }

            @Override
            public void onFailure(Call<KisilerCevap> call, Throwable t) {

                Log.e("Arama Hatası", t.toString());
                alertDialog("Hata", "Kişi bulunurken beklenmeyen bir sorun yaşandı. " +
                                "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz. #1009",
                        R.drawable.rounded_erroricon_24, null, "Tamam");
            }
        });
    }

    /**
     * Restful DB ile kişi kaydetme işlemi - RETROFIT kullanarak
     */
    void insertRetrofit() {

        kisiInterface = ApiUtils.getKisilerInterface();

        BottomSheetDialog bottomSheet = new BottomSheetDialog(this);
        bottomSheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View v = getLayoutInflater().inflate(R.layout.bottom_sheet, null);
        bottomSheet.setContentView(v);
        bottomSheet.getWindow().setGravity(Gravity.BOTTOM);
        bottomSheet.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        bottomSheet.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextInputEditText editTxtName = v.findViewById(R.id.editPersonName);
        TextInputEditText editTxtPhone = v.findViewById(R.id.editPhone);
        TextInputLayout txtLayoutName = v.findViewById(R.id.txtLayoutPersonName);
        TextInputLayout txtLayoutPhone = v.findViewById(R.id.txtLayoutPhone);
        Button btnSubmit = v.findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(view ->{

            String editGetName = editTxtName.getText().toString().trim();
            String editGetPhone = editTxtPhone.getText().toString().trim();

            if (!editGetName.isEmpty() || !editGetPhone.isEmpty()){

                kisiInterface.insertPeople(editGetName, editGetPhone).enqueue(new Callback<CrudCevap>() {
                    @Override
                    public void onResponse(Call<CrudCevap> call, retrofit2.Response<CrudCevap> response) {

                        Snackbar.make(bind.coordinatorLayout, editGetName + " kişisi başarıyla kaydedildi.", Snackbar.LENGTH_LONG).show();
                        listRetrofit();
                        bottomSheet.dismiss();
                    }

                    @Override
                    public void onFailure(Call<CrudCevap> call, Throwable t) {

                        Log.e("Kaydetme Hatası", t.toString());
                        alertDialog("Hata", "Kişi kaydedilirken beklenmeyen bir sorun yaşandı. " +
                                        "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz. #1008",
                                R.drawable.rounded_erroricon_24, null, "Tamam");
                    }
                });
            } else {
                txtLayoutName.setError("Bu alan boş geçilemez.");
                txtLayoutPhone.setError("Bu alan boş geçilemez.");
            }
        });
        bottomSheet.show();
    }

    /**
     * Restful DB ile kişileri listeleme işlemi - RETROFIT kullanarak
     */
    void listRetrofit() {

        kisiInterface = ApiUtils.getKisilerInterface();

        kisiInterface.allPeopleList().enqueue(new Callback<KisilerCevap>() {
            @Override
            public void onResponse(Call<KisilerCevap> call, retrofit2.Response<KisilerCevap> response) {

                List<Kisiler> people = response.body().getKisiler();
                adapter = new KisilerAdapter(MainActivity.this, people, kisiInterface);
                bind.rv.setAdapter(adapter);
            }

            @Override
            public void onFailure(Call<KisilerCevap> call, Throwable t) {

                Log.e("Listeleme Hatası", t.toString());
                alertDialog("Hata", "Kişiler listelenirken beklenmeyen bir sorun yaşandı. " +
                                "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz. #1007",
                        R.drawable.rounded_erroricon_24, null, "Tamam");
            }
        });
    }

    /**
     * Rest API web servis ile kişi ekleme - VOLLEY kullanarak
     */
    void ekleVolley(String url) {

        inflater = LayoutInflater.from(this);
        View v = inflater.inflate(R.layout.alertview_design, null);

        TextInputEditText editTxtAd = v.findViewById(R.id.editTextAd);
        TextInputEditText editTxtTel = v.findViewById(R.id.editTextTel);
        TextInputLayout txtLayoutAd = v.findViewById(R.id.txtLayoutAd);
        TextInputLayout txtLayoutTel = v.findViewById(R.id.txtLayoutTel);

        ad = new AlertDialog.Builder(MainActivity.this);
        ad.setTitle("Yeni Kişi Ekle");
        ad.setView(v);
        ad.setIcon(R.drawable.add_icon_24);

        ad.setPositiveButton("Kaydet", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                String editKisiAd = editTxtAd.getText().toString().trim();
                String editKisiTel = editTxtTel.getText().toString().trim();

                if (!editKisiAd.isEmpty() || !editKisiTel.isEmpty()) {

                    StringRequest req = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {

                            listeleVolley("https://restfuldb.onatsomer.com/kisiler/tum_kisiler.php");
                            Toast.makeText(MainActivity.this, editKisiAd + " Kişisi başarıyla kaydedildi.", Toast.LENGTH_LONG).show();
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {

                            Log.e("** Kişi Ekleme Hata **", error.toString());
                            alertDialog("Hata #1003", "Kişi kaydedilirken beklenmeyen bir sorun yaşandı. " +
                                            "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz.",
                                    R.drawable.rounded_erroricon_24, null, "Tamam");
                        }
                    }) {
                        @Nullable
                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {

                            Map<String, String> params = new HashMap<>();
                            params.put("kisi_ad", editKisiAd);
                            params.put("kisi_tel", editKisiTel);
                            return params;
                        }
                    };
                    Volley.newRequestQueue(MainActivity.this).add(req);
                } else {

                    txtLayoutAd.setError("Bu alan boş geçilemez.");
                    txtLayoutTel.setError("Bu alan boş geçilemez.");
                }
            }
        });
        ad.setNegativeButton("Vazgeç", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        }).create().show();
    }

    /**
     * Web serviste listelenen kişileri search işlemi - VOLLEY kullanarak
     *
     * @param kelime
     */
    void araVolley(String kelime, String url) {

        StringRequest req = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                kisilerArrayList = new ArrayList<>();

                try {
                    JSONObject jsonObject = new JSONObject(response);
                    JSONArray kisiArray = jsonObject.getJSONArray("kisiler");

                    for (int i = 0; i < kisiArray.length(); i++) {

                        JSONObject k = kisiArray.getJSONObject(i);
                        int kisiID = k.getInt("kisi_id");
                        String kisiAd = k.getString("kisi_ad");
                        String kisiTel = k.getString("kisi_tel");

                        Kisiler kisi = new Kisiler(kisiID, kisiAd, kisiTel);
                        kisilerArrayList.add(kisi);
                    }
                    veriCekme();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Log.e("** Kişi Arama Hata **", error.toString());
                alertDialog("Hata #1002", "Veri arama yapılırken beklenmeyen bir sorun yaşandı. " +
                                "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz.",
                        R.drawable.rounded_erroricon_24, null, "Tamam");
            }
        }) {
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {

                Map<String, String> params = new HashMap<>();
                params.put("kisi_ad", kelime);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(req);
    }

    /**
     * Kişileri listeleme - VOLLEY kullanarak
     */
    void listeleVolley(String url) {

        StringRequest req = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                kisilerArrayList = new ArrayList<>();

                try {
                    JSONObject jsonObject = new JSONObject(response);
                    JSONArray kisiArray = jsonObject.getJSONArray("kisiler");

                    for (int i = 0; i < kisiArray.length(); i++) {

                        JSONObject k = kisiArray.getJSONObject(i);
                        int kisiID = k.getInt("kisi_id");
                        String kisiAd = k.getString("kisi_ad");
                        String kisiTel = k.getString("kisi_tel");

                        Kisiler kisi = new Kisiler(kisiID, kisiAd, kisiTel);
                        kisilerArrayList.add(kisi);
                    }
                    veriCekme();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Log.e("** Kişi Listeleme Hata **", error.toString());
                alertDialog("Hata #1001", "Kişiler listelenirken beklenmeyen bir sorun yaşandı. " +
                                "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz.",
                        R.drawable.rounded_erroricon_24, null, "Tamam");
            }
        });
        Volley.newRequestQueue(MainActivity.this).add(req);
    }

    /**
     * Alert Dialog kullanımı için temel şablon.
     *
     * @param msgTitle
     * @param msgDescription
     * @param msgIconUrl
     * @param positiveBtnTxt
     */
    void alertDialog(String msgTitle, String msgDescription, int msgIconUrl, View view, String positiveBtnTxt) {

        ad = new AlertDialog.Builder(MainActivity.this);
        ad.setTitle(msgTitle);
        ad.setIcon(msgIconUrl);
        ad.setMessage(msgDescription);
        ad.setView(view);

        if (msgDescription == null || view == null) {
            msgDescription = "";
            view = null;
        }

        ad.setPositiveButton(positiveBtnTxt, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        ad.create().show();
    }

    /**
     * Kişi eklemek için ilk aşamada kullanılan yöntem - SQLITE DB ile
     */
    void alertGoster() {

        try {
            LayoutInflater inflater = LayoutInflater.from(this);
            View v = inflater.inflate(R.layout.alertview_design, null);

            TextInputEditText editTxtAd = v.findViewById(R.id.editTextAd);
            TextInputEditText editTxtTel = v.findViewById(R.id.editTextTel);
            TextInputLayout txtLayoutAd = v.findViewById(R.id.txtLayoutAd);
            TextInputLayout txtLayoutTel = v.findViewById(R.id.txtLayoutTel);

            AlertDialog.Builder ad = new AlertDialog.Builder(this);
            ad.setTitle("Yeni Kişi Ekle");
            ad.setIcon(R.drawable.add_icon_24);
            ad.setView(v);

            ad.setPositiveButton("Kaydet", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {

                    String kisiAd = editTxtAd.getText().toString().trim();
                    String kisiTel = editTxtTel.getText().toString().trim();

                    if (Objects.requireNonNull(editTxtAd.getText().toString().isEmpty() & editTxtTel.getText().toString().isEmpty())) {

                        txtLayoutAd.setError("Lütfen bu alanı doldurun.");
                        txtLayoutTel.setError("Lütfen bu alanı doldurun.");
                    } else {

                       /* new Kisilerdao().kisiEkle(dbc, kisiAd, kisiTel);
                        kisilerArrayList = new Kisilerdao().tumKisiler(dbc);
                        */

                        Snackbar.make(editTxtAd, "Kişi başarıyla kaydedildi.", Snackbar.LENGTH_SHORT).show();
                    }
                }
            });

            ad.setNegativeButton("İptal", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                }
            });
            ad.create().show();

        } catch (Exception e) {
            Log.e("KİŞİ EKLEME HATASI", String.valueOf(e));
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.toolbar_menu, menu);

        MenuItem menuItem = menu.findItem(R.id.action_search);
        SearchView sv = (SearchView) menuItem.getActionView();
        sv.setOnQueryTextListener(this);

        return super.onCreateOptionsMenu(menu);
    }

    /**
     * ERİŞİM: ...implements SearchView.OnQueryTextListener > onCreateOptionsMenu > onQueryTextSubmit methodu
     * Toolbar üzerinde çalışarak klavyeden harf girildiğinde sonuç görmek için Enter'a basmak gerektiriyor.
     *
     * @param query
     * @return
     */
    @Override
    public boolean onQueryTextSubmit(String query) {

        if (kisilerArrayList != null){
            searchRetrofit(query);
        }
        return false;
    }

    /**
     * ERİŞİM: ...implements SearchView.OnQueryTextListener > onCreateOptionsMenu > onQueryTextChange methodu
     * Toolbar üzerinde çalışarak klavyeden harf girildiğinde anlık sonuç listeliyor.
     *
     * @param newText the new content of the query text field.
     * @return
     */
    @Override
    public boolean onQueryTextChange(String newText) {

        if (kisilerArrayList != null) {

            searchRetrofit(newText);
            //SQLITE Kullanım: kisilerArrayList = new Kisilerdao().kisiArama(dbc, newText);
        } else {
            bind.txtHata.setVisibility(View.VISIBLE);
        }
        return false;
    }
}