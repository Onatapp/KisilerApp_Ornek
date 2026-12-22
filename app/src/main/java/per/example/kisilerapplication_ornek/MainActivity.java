package per.example.kisilerapplication_ornek;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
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
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import per.example.kisilerapplication_ornek.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {
    private ArrayList<Kisiler> kisilerArrayList;
    private KisilerAdapter adapter;
    private ActivityMainBinding bind;
    private LayoutInflater inflater;
    private AlertDialog.Builder ad;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bind = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(bind.getRoot());

        kisilerArrayList = new ArrayList<>();
        setSupportActionBar(bind.toolbar);
        bind.rv.setHasFixedSize(true);
        bind.rv.setLayoutManager(new LinearLayoutManager(this));

        listeleVolley("https://restfuldb.onatsomer.com/kisiler/tum_kisiler.php");

        bind.fab.setOnClickListener(view -> {

            ekleVolley("https://restfuldb.onatsomer.com/kisiler/insert_kisiler.php");
        });
    }

    public void veriCekme() {

        bind.txtHata.setVisibility(View.INVISIBLE);
        try {
            adapter = new KisilerAdapter(this, kisilerArrayList);
            bind.rv.setAdapter(adapter);

        } catch (NullPointerException e) {
            bind.txtHata.setVisibility(View.VISIBLE);
            Log.e("VERİ YÜKLEME HATASI", e.toString());
        }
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

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {

        if (kisilerArrayList != null) {

            araVolley(newText, "https://restfuldb.onatsomer.com/kisiler/tum_kisiler_arama.php");
            //SQLITE Kullanım: kisilerArrayList = new Kisilerdao().kisiArama(dbc, newText);
        } else {
            bind.txtHata.setVisibility(View.VISIBLE);
        }
        return true;
    }
}