package com.samsong.app.product.ui.outsourced;

import android.os.AsyncTask;

import com.samsong.app.product.MainActivity;
import com.samsong.app.product.model.CodeAndValueItem;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.Response;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class OutsourcedIncomeViewModel extends ViewModel {

    private MutableLiveData<String> barcodeText;
    private MutableLiveData<String> positionText;
    private MutableLiveData<List<CodeAndValueItem>> incomeTypeList;
    private MutableLiveData<Integer> boxCount;

    public OutsourcedIncomeViewModel() {
        this.barcodeText = new MutableLiveData<>();
        this.barcodeText.setValue("");
        this.boxCount = new MutableLiveData<>();
        this.boxCount.setValue(0);
        this.positionText = new MutableLiveData<>();
        this.positionText.setValue("");

        initIncomeTypeList();
    }

    private void initIncomeTypeList() {
        incomeTypeList = new MutableLiveData<>();

        new AsyncTask() {
            @Override
            protected Object doInBackground(Object[] objects) {
                OkHttpClient client = new OkHttpClient();

                Request request = new Request.Builder()
                        .url(String.format("%s/pda/outsourced/product/income/types", MainActivity.API_SERVER))
                        .build();

                List<CodeAndValueItem> list = new ArrayList<>();

                try {
                    Response response = client.newCall(request).execute();
                    JSONArray types = new JSONArray(response.body().string());

                    for (int i = 0; i < types.length(); i++) {
                        JSONObject obj = (JSONObject) types.get(i);
                        list.add(new CodeAndValueItem(obj.getString("code"), obj.getString("name")));
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }

                return list;
            }

            @Override
            protected void onPostExecute(Object o) {
                super.onPostExecute(o);
                incomeTypeList.setValue((List<CodeAndValueItem>) o);
            }
        }.execute();
    }

    public MutableLiveData<String> getBarcodeText() {
        return barcodeText;
    }

    public MutableLiveData<String> getPositionText() {
        return positionText;
    }

    public LiveData<List<CodeAndValueItem>> getIncomeList() {
        return this.incomeTypeList;
    }

    public MutableLiveData<Integer> getBoxCount() {
        return this.boxCount;
    }
}
