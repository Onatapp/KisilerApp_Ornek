package per.example.kisilerapplication_ornek;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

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

import per.example.kisilerapplication_ornek.retrofit.ApiUtils;
import per.example.kisilerapplication_ornek.retrofit.CrudCevap;
import per.example.kisilerapplication_ornek.retrofit.KisilerCevap;
import per.example.kisilerapplication_ornek.retrofit.KisilerInterface;
import retrofit2.Call;
import retrofit2.Callback;

public class KisilerAdapter extends RecyclerView.Adapter<KisilerAdapter.CardNesneTutucu> {
    public Context context;
    public List<Kisiler> kisilerList;
    public KisilerInterface kisiInterface;

    public KisilerAdapter(Context context, List<Kisiler> kisilerList, KisilerInterface kisiInterface) {
        this.context = context;
        this.kisilerList = kisilerList;
        this.kisiInterface = kisiInterface;
    }

    public class CardNesneTutucu extends RecyclerView.ViewHolder {
        public TextView txtAd;
        public ImageView imgPopupMenu;
        public ImageButton imgBtnPhone;

        public CardNesneTutucu(@NonNull View itemView) {
            super(itemView);
            imgPopupMenu = itemView.findViewById(R.id.imgPopupMenu);
            txtAd = itemView.findViewById(R.id.txtAd);
            imgBtnPhone = itemView.findViewById(R.id.imgBtnPhone);
        }
    }

    @NonNull
    @Override
    public CardNesneTutucu onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.kisi_card_tasarim, parent, false);
        return new CardNesneTutucu(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CardNesneTutucu holder, int position) {

        Kisiler kisi = kisilerList.get(position);

        holder.txtAd.setText(kisi.getKisiAd());
        holder.imgBtnPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Toast.makeText(context, kisi.getKisiAd() + " Aranıyor...", Toast.LENGTH_LONG).show();
            }
        });

        holder.imgPopupMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                PopupMenu popupMenu = new PopupMenu(context, holder.imgPopupMenu);
                popupMenu.getMenuInflater().inflate(R.menu.popup_cardmenu, popupMenu.getMenu());

                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {

                        if (item.getItemId() == R.id.action_guncelle) {
                            updateRetrofit(kisi, holder);

                        } else if (item.getItemId() == R.id.action_sil) {

                            deleteRetrofit(kisi.getKisiID(), kisi.getKisiAd(), holder);
                        }
                        return true;
                    }
                });

                popupMenu.show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return kisilerList.size();
    }

    /**
     * Restful DB ile kişiyi güncelleme işlemi - RETROFIT kullanarak
     * Bottom Sheet kullanıldı
     *
     * @param param
     * @param holder
     */
    void updateRetrofit(Kisiler param, CardNesneTutucu holder) {

        kisiInterface = ApiUtils.getKisilerInterface();

        BottomSheetDialog bottomSheet = new BottomSheetDialog(context);
        bottomSheet.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View v = LayoutInflater.from(context).inflate(R.layout.bottom_sheet, null);
        bottomSheet.setContentView(v);
        bottomSheet.getWindow().setGravity(Gravity.BOTTOM);
        bottomSheet.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        bottomSheet.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextInputEditText editPersonName = v.findViewById(R.id.editPersonName);
        TextInputEditText editPhone = v.findViewById(R.id.editPhone);
        TextInputLayout txtLayoutName = v.findViewById(R.id.txtLayoutPersonName);
        TextInputLayout txtLayoutPhone = v.findViewById(R.id.txtLayoutPhone);
        Button btnSubmit = v.findViewById(R.id.btnSubmit);
        TextView txtBottomSheetName = v.findViewById(R.id.txtBottomSheetName);

        txtBottomSheetName.setText("Kişi Güncelle");
        editPersonName.setText(param.getKisiAd());
        editPhone.setText(param.getKisiTelefon());

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String editGetName = editPersonName.getText().toString().trim();
                String editGetPhone = editPhone.getText().toString().trim();

                if (!editGetName.isEmpty() || !editGetPhone.isEmpty()) {

                    kisiInterface.updatePeople(param.getKisiID(), editGetName, editGetPhone).enqueue(new Callback<CrudCevap>() {
                        @Override
                        public void onResponse(Call<CrudCevap> call, retrofit2.Response<CrudCevap> response) {

                            Snackbar.make(context, holder.txtAd, editGetName + " isimli kişi başarıyla güncellendi.", Snackbar.LENGTH_LONG).show();
                            listRetrofit();
                            bottomSheet.dismiss();
                        }

                        @Override
                        public void onFailure(Call<CrudCevap> call, Throwable t) {

                            Log.e("Güncelleme Hatası", t.toString());
                            alertDialog("Hata", "Kişi güncellenirken beklenmeyen bir sorun yaşandı. " +
                                            "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz. #1012",
                                    R.drawable.rounded_erroricon_24, null, "Tamam");
                        }
                    });
                } else {

                    txtLayoutName.setError("Bu alan boş geçilemez.");
                    txtLayoutPhone.setError("Bu alan boş geçilemez.");
                }
            }
        });
        bottomSheet.show();
    }

    /**
     * RESTFUL DB ile kişiyi silme işlemi - RETROFIT kullanarak
     *
     * @param kisiID
     * @param kisiAd
     * @param holder
     */
    void deleteRetrofit(int kisiID, String kisiAd, CardNesneTutucu holder) {

        AlertDialog.Builder alertmsg = new AlertDialog.Builder(context);
        alertmsg.setTitle("(!) Kişiyi Kalıcı Sil");
        alertmsg.setIcon(R.drawable.rounded_deleteicon_24);
        alertmsg.setMessage(kisiAd + " isimli seçtiğiniz kişiyi silmeyi onaylıyor musunuz?");

        alertmsg.setPositiveButton("Evet, sil", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                kisiInterface.deletePeople(kisiID).enqueue(new Callback<CrudCevap>() {
                    @Override
                    public void onResponse(Call<CrudCevap> call, retrofit2.Response<CrudCevap> response) {

                        Snackbar.make(context, holder.imgBtnPhone, kisiAd + " isimli seçtiğiniz kişi başarıyla silindi.", Snackbar.LENGTH_LONG).show();
                        listRetrofit();
                    }

                    @Override
                    public void onFailure(Call<CrudCevap> call, Throwable t) {

                        Log.e("Silme Hatası", t.toString());
                        alertDialog("Hata", "Kişi silinirken beklenmeyen bir sorun yaşandı. " +
                                        "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz. #1010",
                                R.drawable.rounded_erroricon_24, null, "Tamam");
                    }
                });
            }
        });
        alertmsg.setNegativeButton("Hayır", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        }).create().show();
    }

    /**
     * Adapter içerisinde kişi listesini yenilemek için kullanılır. - RETROFIT ile
     */
    void listRetrofit() {

        kisiInterface = ApiUtils.getKisilerInterface();

        kisiInterface.allPeopleList().enqueue(new Callback<KisilerCevap>() {
            @Override
            public void onResponse(Call<KisilerCevap> call, retrofit2.Response<KisilerCevap> response) {

                kisilerList = response.body().getKisiler();
                notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<KisilerCevap> call, Throwable t) {

                Log.e("Listeleme Hatası", t.toString());
                alertDialog("Hata", "Kişiler listelenirken beklenmeyen bir sorun yaşandı. " +
                                "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz. #1011",
                        R.drawable.rounded_erroricon_24, null, "Tamam");
            }
        });
    }

    /**
     * Web servisten tüm kişileri listeleme işlemi - VOLLEY kullanarak
     *
     * @param url
     */
    void kisiListele(String url) {

        StringRequest req = new StringRequest(Request.Method.GET, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                kisilerList = new ArrayList<>();

                try {
                    JSONObject jsonObject = new JSONObject(response);
                    JSONArray kisiArray = jsonObject.getJSONArray("kisiler");

                    for (int i = 0; i < kisiArray.length(); i++) {

                        JSONObject k = kisiArray.getJSONObject(i);
                        int kisiID = k.getInt("kisi_id");
                        String kisiAd = k.getString("kisi_ad");
                        String kisiTel = k.getString("kisi_tel");

                        Kisiler kisi = new Kisiler(kisiID, kisiAd, kisiTel);
                        kisilerList.add(kisi);
                    }
                    notifyDataSetChanged();

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Log.e("** Kişi Listeleme Hata **", error.toString());
                alertDialog("Hata", "Kişiler listelenirken beklenmeyen bir sorun yaşandı. " +
                                "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz. #1005",
                        R.drawable.rounded_erroricon_24, null, "Tamam");
            }
        });
        Volley.newRequestQueue(context).add(req);
    }

    /**
     * Basit kullanıcı mesajları için AlertDialog şablonu
     *
     * @param msgTitle
     * @param msgDescription
     * @param msgIconUrl
     * @param view
     * @param positiveBtnTxt
     */
    void alertDialog(String msgTitle, String msgDescription, int msgIconUrl, View view, String positiveBtnTxt) {

        AlertDialog.Builder ad = new AlertDialog.Builder(context);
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
     * Kişi silme işlemi - VOLLEY kullanarak
     *
     * @param kisi
     * @param holder
     * @param url
     */
    void kisiSil(Kisiler kisi, CardNesneTutucu holder, String url) {

        AlertDialog.Builder alertmsg = new AlertDialog.Builder(context);
        alertmsg.setTitle("(!) Kişiyi Kalıcı Sil");
        alertmsg.setIcon(R.drawable.rounded_deleteicon_24);
        alertmsg.setMessage(kisi.getKisiAd() + "\nSeçtiğiniz kişiyi silmeyi onaylıyor musunuz?");

        alertmsg.setPositiveButton("Evet, sil", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                StringRequest req = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Snackbar.make(context, holder.imgPopupMenu, "Kişi başarıyla silindi.", Snackbar.LENGTH_LONG).show();
                        kisiListele("https://restfuldb.onatsomer.com/kisiler/tum_kisiler.php");
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        Log.e("** Kişi Silme Hata **", error.toString());
                        alertDialog("Hata #1004", "Kişi silinirken beklenmeyen bir sorun yaşandı. " +
                                        "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz.",
                                R.drawable.rounded_erroricon_24, null, "Tamam");
                    }
                }) {
                    @Nullable
                    @Override
                    protected Map<String, String> getParams() throws AuthFailureError {

                        Map<String, String> params = new HashMap<>();
                        params.put("kisi_id", String.valueOf(kisi.getKisiID()));
                        return params;
                    }
                };
                Volley.newRequestQueue(context).add(req);
            }
        });
        alertmsg.setNegativeButton("Vazgeç", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        }).create().show();
    }

    /**
     * Kişi güncelleme işlemi - VOLLEY kullanarak
     *
     * @param param
     * @param url
     */
    void kisiGuncelle(Kisiler param, String url) {

        LayoutInflater inflater = LayoutInflater.from(context);
        View v = inflater.inflate(R.layout.alertview_design, null);

        TextInputEditText editPersonName = v.findViewById(R.id.editTextAd);
        TextInputEditText editPersonPhone = v.findViewById(R.id.editTextTel);
        TextInputLayout txtLayoutName = v.findViewById(R.id.txtLayoutAd);
        TextInputLayout txtLayoutPhone = v.findViewById(R.id.txtLayoutTel);

        editPersonName.setText(param.getKisiAd());
        editPersonPhone.setText(param.getKisiTelefon());

        AlertDialog.Builder ad = new AlertDialog.Builder(context);
        ad.setTitle("Kişiyi Güncelle");
        ad.setIcon(R.drawable.updateicon_24);
        ad.setView(v);

        ad.setPositiveButton("Kaydet", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                String kisiAd = editPersonName.getText().toString().trim();
                String kisiTel = editPersonPhone.getText().toString().trim();

                if (!kisiAd.isEmpty() || !kisiTel.isEmpty()) {

                    StringRequest req = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {

                            notifyDataSetChanged();
                            Toast.makeText(context, kisiAd + " Kişisi Başarıyla Güncellendi.", Toast.LENGTH_LONG).show();
                        }
                    }, error -> {

                        Log.e("*** Kişi Güncelleme Hata ***", error.toString());
                        alertDialog("Hata #1006", "Kişi güncellenirken beklenmeyen bir sorun oldu. " +
                                "Lütfen bu durumu aşağıdaki e-posta adresi ile geliştiriciye bildiriniz.", R.drawable.rounded_erroricon_24, null, "Tamam");
                    }) {
                        @Nullable
                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {

                            Map<String, String> params = new HashMap<>();
                            params.put("kisi_id", String.valueOf(param.getKisiID()));
                            params.put("kisi_ad", kisiAd);
                            params.put("kisi_tel", kisiTel);
                            return params;
                        }
                    };
                    Volley.newRequestQueue(context).add(req);

                } else {

                    txtLayoutName.setError("Lütfen bu alanı doldurun!");
                    txtLayoutPhone.setError("Lütfen bu alanı doldurun!");
                }
            }
        });
        ad.setNegativeButton("Vazgeç", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        }).create().show();

        /* SQLITE Kullanımı: new Kisilerdao().kisiGuncelle(dbc, kisi.getKisiID(), kisiAd, kisiTel);
        kisilerList = new Kisilerdao().tumKisiler(dbc); */
    }
}