package com.samsong.app.product.ui.outgo;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Vibrator;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProviders;

import com.samsong.app.product.BoxTagListAdapter;
import com.samsong.app.product.MainActivity;
import com.samsong.app.product.R;
import com.samsong.app.product.model.BoxTagItem;
import com.samsong.app.product.model.CodeAndValueItem;
import com.squareup.okhttp.MediaType;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.RequestBody;
import com.squareup.okhttp.Response;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class OutgoFragment extends Fragment {

    private final int VALID_BARCODE_LEGHTH = 7;
    private final int VALID_BARCODE_POSITION_LEGHTH = 1;
    private final int VALID_BARCODE_INSTRUCTION_LEGHTH = 2;

    private OutgoViewModel outgoViewModel;


    private BroadcastReceiver barcodeBoradcastReceiver;
    private IntentFilter intentFilter;

    private BoxTagListAdapter listAdapter;

    public OutgoFragment(){
        //바코드 핸들러 처리.
        //바코드 스캔에 대한 인텐트 브로드캐스팅을 리스닝한다.
        this.barcodeBoradcastReceiver = new BroadcastReceiver(){
            @Override
            public void onReceive(Context context, Intent intent) {

                HandleBarcodeBroadcast(intent);

            }
        };

        // 스캔 방송 청취 준비.
        this.intentFilter = new IntentFilter();
        intentFilter.addAction("com.android.server.scannerservice.broadcast");
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {


        //뷰모델 생성.
        outgoViewModel =
                ViewModelProviders.of(this).get(OutgoViewModel.class);
        final View root = inflater.inflate(R.layout.fragment_outgo, container, false);


        // 위치, instruction, 바코드 창 바인딩.
        final TextView positionUI = root.findViewById(R.id.te_position);
        positionUI.setInputType(InputType.TYPE_NULL);
        outgoViewModel.getPositionText().observe(this, new Observer<String>() {
            @Override
            public void onChanged(@Nullable String s) {
                positionUI.setText(s);
            }
        });

        final TextView instructionUI = root.findViewById(R.id.te_instruction);
        instructionUI.setInputType(InputType.TYPE_NULL);
        outgoViewModel.getInstructionText().observe(this, new Observer<String>() {
            @Override
            public void onChanged(@Nullable String s) {
                instructionUI.setText(s);
            }
        });

        final TextView barcodeUI = root.findViewById(R.id.te_barcode);
        barcodeUI.setInputType(InputType.TYPE_NULL);
        outgoViewModel.getBarcodeText().observe(this, new Observer<String>() {
            @Override
            public void onChanged(@Nullable String s) {
                barcodeUI.setText(s);
            }
        });


        //출고 유형 바인딩.
        final Spinner outgoTypeSpinner = root.findViewById(R.id.outgoType);

        outgoViewModel.getOutgoList().observe(this, new Observer<List<CodeAndValueItem>>() {
            @Override
            public void onChanged(List<CodeAndValueItem> maps) {
                ArrayAdapter<CodeAndValueItem> adapter = new ArrayAdapter<>(getContext(),android.R.layout.simple_spinner_dropdown_item,maps);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                outgoTypeSpinner.setAdapter(adapter);
            }
        });


        //출고처 바인딩.
        final Spinner destSpinner = root.findViewById(R.id.outgoPartner);

        outgoViewModel.getDestinationList().observe(this, new Observer<List<CodeAndValueItem>>() {
            @Override
            public void onChanged(List<CodeAndValueItem> maps) {
                ArrayAdapter<CodeAndValueItem> adapter = new ArrayAdapter<>(getContext(),android.R.layout.simple_spinner_dropdown_item,maps);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                destSpinner.setAdapter(adapter);
            }
        });



        //박스 수량 바인딩.
        final TextView boxCount = root.findViewById(R.id.tv_box);
        outgoViewModel.getBoxCount().observe(this, new Observer<Integer>() {
            @Override
            public void onChanged(Integer count) {
                boxCount.setText(count.toString());
            }
        });



        //리스트 바인딩.
        final ListView bufferList= root.findViewById(R.id.list_buffer);

        final List<BoxTagItem> list = new ArrayList<>();

        //list.add(new BoxTagItem("test","CUTA03-2600NNB-02V","ABCDADF-1","S00112","P000001","P12123","OA11AA01",3000));

        this.listAdapter = new BoxTagListAdapter(this.getActivity(),list);
        bufferList.setAdapter(listAdapter);

        bufferList.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long l) {
                final BoxTagItem item = listAdapter.getItem(i);
                String msg = String.format("Do want to delete this item? [No:%s,Lot:%s,Qty:%d]?",item.getPartNo(),item.getLot(),item.getAmount());
                AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                dlgBuilder.setMessage(msg);
                dlgBuilder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        listAdapter.remove(item);
                        outgoViewModel.getBoxCount().setValue(listAdapter.getCount());
                    }
                });
                dlgBuilder.setNegativeButton("CANCEL",null);
                dlgBuilder.create().show();
                return true;
            }
        });


        //list clear 버튼 이벤트.
        final Button resetButton = root.findViewById(R.id.btn_reset);

        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(listAdapter.getCount()>0){
                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                    builder.setTitle(getString(R.string.app_name));
                    builder.setMessage(getString(R.string.confirm_list_reset));
                    builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {

                            outgoViewModel.getBarcodeText().setValue("");
                            outgoViewModel.getBoxCount().setValue(0);
                            outgoViewModel.getPositionText().setValue("");
                            outgoViewModel.getInstructionText().setValue("");
                            listAdapter.clear();
                        }
                    });
                    builder.setNegativeButton("CANCEL",null);

                    builder.show();
                }
            }
        });

        // 저장버튼 이벤트.
        final Button saveButton = root.findViewById(R.id.btn_save);
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if(listAdapter.getCount()>0){
                    // 먼저 저장할 내용을 json 형태로 준비한다.
                    final JSONObject jsonBody = new JSONObject();

                    final Spinner outgoTypeSpinner = root.findViewById(R.id.outgoType);
                    final Spinner outgoPartnerSpinner = root.findViewById(R.id.outgoPartner);

                    CodeAndValueItem outgoType = (CodeAndValueItem)(outgoTypeSpinner.getSelectedItem());
                    CodeAndValueItem destination = (CodeAndValueItem)(outgoPartnerSpinner.getSelectedItem());

                    // 출고유형 없이는 저장하지 않는다.
                    if(outgoType==null){
                        Vibrator v = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
                        v.vibrate(300);
                        String msg = getString(R.string.no_outgo_type);
                        AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                        dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                        dlgBuilder.setMessage(msg);
                        dlgBuilder.setPositiveButton("OK",null);
                        dlgBuilder.create().show();
                        return;
                    }

                    // 출고처 없이는 저장하지 않는다.
                    if(destination==null){
                        Vibrator v = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
                        v.vibrate(300);
                        String msg = getString(R.string.no_outgo_destination);
                        AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                        dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                        dlgBuilder.setMessage(msg);
                        dlgBuilder.setPositiveButton("OK",null);
                        dlgBuilder.create().show();
                        return;
                    }

                    try{
                        jsonBody.put("type",outgoType.getCode());
                        jsonBody.put("dest",destination.getCode());
                        JSONArray array = new JSONArray();
                        for(int i=0; i<listAdapter.getCount(); i++){
                            JSONObject obj = new JSONObject();
                            BoxTagItem item = listAdapter.getItem(i);
                            obj.put("order",item.getOrderID());
                            obj.put("item",item.getPartNo());
                            obj.put("lot",item.getLot());
                            obj.put("amount",item.getAmount());
                            obj.put("po",item.getPONo());
                            obj.put("position",positionUI.getText().toString());
                            obj.put("instructionId",instructionUI.getText().toString());

                            array.put(obj);
                        }
                        jsonBody.put("tags",array);
                    }catch (Exception ex){
                        ;
                    }

                    // db에 저장 요청을 한다.
                    final ProgressBar loader = (ProgressBar)root.findViewById(R.id.pb_loader);
                    loader.setVisibility(View.VISIBLE);
                    loader.setIndeterminate(true);
                    AsyncTask apiTask = new AsyncTask() {
                        @Override
                        protected Object doInBackground(Object[] objects) {
                            OkHttpClient client = new OkHttpClient();

                            RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"),jsonBody.toString());
                            Request request = new Request.Builder()
                                    .url(String.format("%s/pda/product/outgo", MainActivity.API_SERVER))
                                    .post(body)
                                    .build();

                            Response response = null;
                            JSONObject result = new JSONObject();
                            try{
                                response = client.newCall(request).execute();

                                result= new JSONObject(response.body().string());

                            }catch (Exception ex){
                                try{result.put("error",ex.getMessage());}catch (Exception e){}
                            }

                            return result;
                        }

                        @Override
                        protected void onPostExecute(Object o) {
                            super.onPostExecute(o);

                            loader.setVisibility(View.INVISIBLE);
                            loader.setIndeterminate(false);

                            JSONObject result = (JSONObject)o;

                            boolean hasError = result.has("error");
                            if(hasError){
                                Vibrator v = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
                                v.vibrate(300);
                                String msg = getString(R.string.msg_fail_to_save_outgo);
                                AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                                dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                                dlgBuilder.setMessage(msg);
                                dlgBuilder.setPositiveButton("OK",null);
                                dlgBuilder.create().show();
                                return;
                            }else{
                                String msg = getString(R.string.msg_success_to_save_income);
                                AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                                dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                                dlgBuilder.setMessage(msg);
                                dlgBuilder.setPositiveButton("OK",null);
                                dlgBuilder.create().show();

                                outgoViewModel.getBarcodeText().setValue("");
                                outgoViewModel.getBoxCount().setValue(0);
                                outgoViewModel.getPositionText().setValue("");
                                outgoViewModel.getInstructionText().setValue("");
                                listAdapter.clear();
                            }

                        }
                    }.execute();
                }

            }
        });



        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        //불필요한 행동을 줄이려면 로트입력 플래그먼트에서만 바코드 브로드캐스팅을 리스닝 한다.
        getActivity().registerReceiver(this.barcodeBoradcastReceiver,intentFilter);
    }

    @Override
    public void onPause() {
        super.onPause();
        //불필요한 행동을 줄이려면 로트입력 플래그먼트에서만 바코드 브로드캐스팅을 리스닝 한다.
        getActivity().unregisterReceiver(this.barcodeBoradcastReceiver);
    }

    private void HandleBarcodeBroadcast(Intent intent){
        //m3 모바일 pda에 설치된 ScanEmul 앱에서 스캔 결과를 intent broadcasting 하도록 설정한다.
        // 그러면 스캔시 마다 "m3scannerdata" 이름으로 intent가 브로드캐스팅 된다.

       // String data = intent.getStringExtra("m3scannerdata");


        String data = null;
        if(intent.hasExtra("m3scannerdata")){
            data = intent.getStringExtra("m3scannerdata");
        }
        else{  // honeywell pda는 기본 extrastring이 "data"이다.
            data = intent.getStringExtra("data");
        }

        String[] comps = data.split(",");

        if(comps!=null&&comps.length==VALID_BARCODE_POSITION_LEGHTH){
            this.outgoViewModel.getPositionText().setValue(data);
        }
        else if(comps!=null&&comps.length==VALID_BARCODE_INSTRUCTION_LEGHTH){
            this.outgoViewModel.getInstructionText().setValue(comps[1]);
        }
        else if(comps!=null&&(comps.length==VALID_BARCODE_LEGHTH||comps.length==VALID_BARCODE_LEGHTH-1)){

            this.outgoViewModel.getBarcodeText().setValue(data);

            if(listAdapter.contains(data)){

                Vibrator v = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
                v.vibrate(300);
                String msg = getString(R.string.already_scan);
                AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                dlgBuilder.setMessage(msg);
                dlgBuilder.setPositiveButton("OK",null);
                dlgBuilder.create().show();

            }else{
                String orderID = comps[0];
                String partNo = comps[1];
                String maker = "P000005";
                String lot = comps[2];
                int amount = Integer.parseInt(comps[4]);
                String po = comps.length==VALID_BARCODE_LEGHTH?comps[6]:null;

                BoxTagItem tag = new BoxTagItem(data,partNo,orderID,maker,po,lot,amount);

                listAdapter.add(tag);
                outgoViewModel.getBoxCount().setValue(listAdapter.getCount());
                outgoViewModel.getBarcodeText().setValue("");
            }


        }
        else{
            this.outgoViewModel.getBarcodeText().setValue(data);
            Vibrator v = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
            v.vibrate(300);
            String msg = getString(R.string.wrong_barcode);
            AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
            dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
            dlgBuilder.setMessage(msg);
            dlgBuilder.setPositiveButton("OK",null);
            dlgBuilder.create().show();
            //Toast.makeText(getActivity(),msg,Toast.LENGTH_LONG).show();
        }


    }
}