package com.samsong.app.product.ui.outgo;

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

public class OutgoViewModel extends ViewModel {

    private MutableLiveData<String> barcodeText;
    private MutableLiveData<String> positionText;
    private MutableLiveData<String> instructionText;

    private MutableLiveData<List<CodeAndValueItem>> outgoTypeList;
    private MutableLiveData<List<CodeAndValueItem>> destinationList;

    private MutableLiveData<Integer> boxCount;

    public OutgoViewModel() {
        this.barcodeText = new MutableLiveData<>();
        this.barcodeText.setValue("");
        this.boxCount = new MutableLiveData<>();
        this.boxCount.setValue(0);
        this.positionText = new MutableLiveData<>();
        this.positionText.setValue("");
        this.instructionText = new MutableLiveData<>();
        this.instructionText.setValue("");

        //this.itemList = new MutableLiveData<>();

        initOutgoTypeList();
        initDestinationList();
    }

    private void initOutgoTypeList(){
        outgoTypeList = new MutableLiveData<>();

        AsyncTask dbTask = new AsyncTask() {
            @Override
            protected Object doInBackground(Object[] objects) {
                OkHttpClient client = new OkHttpClient();

                Request request = new Request.Builder()
                        .url(String.format("%s/pda/product/outgo/types", MainActivity.API_SERVER))
                        .build();

                Response response = null;
                List<CodeAndValueItem> list = new ArrayList<>();

                try{

                    response = client.newCall(request).execute();
                    JSONArray types = new JSONArray(response.body().string());

                    for(int i = 0; i<types.length(); i++){
                        JSONObject obj =(JSONObject)types.get(i);
                        list.add(new CodeAndValueItem(obj.getString("code"),obj.getString("name")));
                    }

                }catch (Exception ex){
                    ex.printStackTrace();
                    //Toast.makeText(getActivity(),,Toast.LENGTH_LONG);
                }

                return list;


            }

            @Override
            protected void onPostExecute(Object o){
                super.onPostExecute(o);
                List<CodeAndValueItem> list = (List<CodeAndValueItem>)o;
                outgoTypeList.setValue(list);
            }
        }.execute();

    }


    private void initDestinationList(){
        destinationList = new MutableLiveData<>();

        AsyncTask dbTask = new AsyncTask() {
            @Override
            protected Object doInBackground(Object[] objects) {
                OkHttpClient client = new OkHttpClient();

                Request request = new Request.Builder()
                        .url(String.format("%s/pda/product/outgo/destinations", MainActivity.API_SERVER))
                        .build();

                Response response = null;
                List<CodeAndValueItem> list = new ArrayList<>();

                try{

                    response = client.newCall(request).execute();
                    JSONArray types = new JSONArray(response.body().string());

                    for(int i = 0; i<types.length(); i++){
                        JSONObject obj =(JSONObject)types.get(i);
                        list.add(new CodeAndValueItem(obj.getString("code"),obj.getString("name")));
                    }

                }catch (Exception ex){
                    ex.printStackTrace();
                    //Toast.makeText(getActivity(),,Toast.LENGTH_LONG);
                }

                return list;


            }

            @Override
            protected void onPostExecute(Object o){
                super.onPostExecute(o);
                List<CodeAndValueItem> list = (List<CodeAndValueItem>)o;
                destinationList.setValue(list);
            }
        }.execute();

    }


    public MutableLiveData<String> getBarcodeText() {
        return barcodeText;
    }

    public MutableLiveData<String> getPositionText() {
        return positionText;
    }

    public MutableLiveData<String> getInstructionText() {
        return instructionText;
    }

    public LiveData<List<CodeAndValueItem>> getOutgoList() {return this.outgoTypeList;}
    public LiveData<List<CodeAndValueItem>> getDestinationList() {return this.destinationList;}

    public MutableLiveData<Integer> getBoxCount() {return this.boxCount;}

}