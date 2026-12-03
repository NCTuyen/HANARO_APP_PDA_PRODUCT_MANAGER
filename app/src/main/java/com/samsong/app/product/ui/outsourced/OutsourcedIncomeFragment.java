package com.samsong.app.product.ui.outsourced;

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

public class OutsourcedIncomeFragment extends Fragment {

    // QR: Seq,OrderNo,ProductCode,PartnerCode,Lot,OrderDate,Qty,1,ProcessingUnitCode[,PartnerCode][,BoxNo]
    private final int VALID_QR_MIN_LENGTH = 9;
    private final int VALID_BARCODE_POSITION_LENGTH = 1;

    private OutsourcedIncomeViewModel viewModel;
    private BroadcastReceiver barcodeBroadcastReceiver;
    private IntentFilter intentFilter;
    private BoxTagListAdapter listAdapter;

    public OutsourcedIncomeFragment() {
        this.barcodeBroadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                HandleBarcodeBroadcast(intent);
            }
        };

        this.intentFilter = new IntentFilter();
        intentFilter.addAction("com.android.server.scannerservice.broadcast");
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        viewModel = ViewModelProviders.of(this).get(OutsourcedIncomeViewModel.class);

        final View root = inflater.inflate(R.layout.fragment_outsourced_income, container, false);

        final TextView positionUI = root.findViewById(R.id.te_position);
        positionUI.setInputType(InputType.TYPE_NULL);
        viewModel.getPositionText().observe(this, new Observer<String>() {
            @Override
            public void onChanged(@Nullable String s) {
                positionUI.setText(s);
            }
        });

        final TextView barcodeUI = root.findViewById(R.id.te_barcode);
        barcodeUI.setInputType(InputType.TYPE_NULL);
        viewModel.getBarcodeText().observe(this, new Observer<String>() {
            @Override
            public void onChanged(@Nullable String s) {
                barcodeUI.setText(s);
            }
        });

        final Spinner incomeTypeSpinner = root.findViewById(R.id.outgoType);
        viewModel.getIncomeList().observe(this, new Observer<List<CodeAndValueItem>>() {
            @Override
            public void onChanged(List<CodeAndValueItem> maps) {
                ArrayAdapter<CodeAndValueItem> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, maps);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                incomeTypeSpinner.setAdapter(adapter);
            }
        });

        final TextView boxCount = root.findViewById(R.id.tv_box);
        viewModel.getBoxCount().observe(this, new Observer<Integer>() {
            @Override
            public void onChanged(Integer count) {
                boxCount.setText(count.toString());
            }
        });

        final ListView bufferList = root.findViewById(R.id.list_buffer);
        final List<BoxTagItem> list = new ArrayList<>();
        this.listAdapter = new BoxTagListAdapter(this.getActivity(), list);
        bufferList.setAdapter(listAdapter);

        bufferList.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long l) {
                final BoxTagItem item = listAdapter.getItem(i);
                String msg = String.format("Do want to delete this item? [No:%s,Lot:%s,Qty:%d]?", item.getPartNo(), item.getLot(), item.getAmount());
                AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                dlgBuilder.setMessage(msg);
                dlgBuilder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        listAdapter.remove(item);
                        viewModel.getBoxCount().setValue(listAdapter.getCount());
                    }
                });
                dlgBuilder.setNegativeButton("CANCEL", null);
                dlgBuilder.create().show();
                return true;
            }
        });

        final Button resetButton = root.findViewById(R.id.btn_reset);
        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listAdapter.getCount() > 0) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                    builder.setTitle(getString(R.string.app_name));
                    builder.setMessage(getString(R.string.confirm_list_reset));
                    builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            viewModel.getBoxCount().setValue(0);
                            viewModel.getBarcodeText().setValue("");
                            viewModel.getPositionText().setValue("");
                            listAdapter.clear();
                        }
                    });
                    builder.setNegativeButton("CANCEL", null);
                    builder.show();
                }
            }
        });

        final Button saveButton = root.findViewById(R.id.btn_save);
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listAdapter.getCount() > 0) {
                    final JSONObject jsonBody = new JSONObject();
                    final Spinner typeSpinner = root.findViewById(R.id.outgoType);
                    CodeAndValueItem inputType = (CodeAndValueItem) (typeSpinner.getSelectedItem());

                    if (inputType == null) {
                        Vibrator v = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
                        v.vibrate(300);
                        AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                        dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                        dlgBuilder.setMessage(getString(R.string.no_outsourced_income_type));
                        dlgBuilder.setPositiveButton("OK", null);
                        dlgBuilder.create().show();
                        return;
                    }

                    try {
                        jsonBody.put("type", inputType.getCode());
                        jsonBody.put("user", "PDA");
                        JSONArray array = new JSONArray();
                        for (int i = 0; i < listAdapter.getCount(); i++) {
                            BoxTagItem item = listAdapter.getItem(i);
                            JSONObject obj = new JSONObject();
                            obj.put("qr", item.getScanData());
                            obj.put("position", item.getPosition() != null ? item.getPosition() : "");
                            array.put(obj);
                        }
                        jsonBody.put("tags", array);
                    } catch (Exception ex) {
                        ;
                    }

                    final ProgressBar loader = (ProgressBar) root.findViewById(R.id.pb_loader);
                    loader.setVisibility(View.VISIBLE);
                    loader.setIndeterminate(true);

                    new AsyncTask() {
                        @Override
                        protected Object doInBackground(Object[] objects) {
                            OkHttpClient client = new OkHttpClient();
                            RequestBody body = RequestBody.create(
                                    MediaType.parse("application/json; charset=utf-8"),
                                    jsonBody.toString());
                            Request request = new Request.Builder()
                                    .url(String.format("%s/pda/productstamp/scan", MainActivity.API_SERVER))
                                    .post(body)
                                    .build();

                            JSONObject result = new JSONObject();
                            try {
                                Response response = client.newCall(request).execute();
                                result = new JSONObject(response.body().string());
                            } catch (Exception ex) {
                                try {
                                    result.put("error", ex.getMessage());
                                } catch (Exception e) {
                                }
                            }
                            return result;
                        }

                        @Override
                        protected void onPostExecute(Object o) {
                            super.onPostExecute(o);
                            loader.setVisibility(View.INVISIBLE);
                            loader.setIndeterminate(false);

                            JSONObject result = (JSONObject) o;
                            boolean hasError = result.has("error");
                            if (hasError) {
                                Vibrator v = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
                                v.vibrate(300);
                                AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                                dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                                dlgBuilder.setMessage(getString(R.string.msg_fail_to_save_outsourced_income));
                                dlgBuilder.setPositiveButton("OK", null);
                                dlgBuilder.create().show();
                            } else {
                                AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                                dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                                dlgBuilder.setMessage(getString(R.string.msg_success_to_save_outsourced_income));
                                dlgBuilder.setPositiveButton("OK", null);
                                dlgBuilder.create().show();

                                viewModel.getBarcodeText().setValue("");
                                viewModel.getBoxCount().setValue(0);
                                viewModel.getPositionText().setValue("");
                                listAdapter.clear();
                            }
                        }
                    }.execute();
                }
            }
        });

        return root;
    }

    private void HandleBarcodeBroadcast(Intent intent) {
        String data = null;
        if (intent.hasExtra("m3scannerdata")) {
            data = intent.getStringExtra("m3scannerdata");
        } else {
            data = intent.getStringExtra("data");
        }

        if (data == null) {
            return;
        }
        data = data.trim();

        String[] comps = data.split(",", -1);

        if (comps != null && comps.length == VALID_BARCODE_POSITION_LENGTH) {
            this.viewModel.getPositionText().setValue(data);
        } else if (comps != null && comps.length >= VALID_QR_MIN_LENGTH) {
            this.viewModel.getBarcodeText().setValue(data);
            if (listAdapter.contains(data)) {
                Vibrator v = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
                v.vibrate(300);
                AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                dlgBuilder.setMessage(getString(R.string.already_scan));
                dlgBuilder.setPositiveButton("OK", null);
                dlgBuilder.create().show();
            } else {
                try {
                    // 0:Seq 1:OrderNo 2:ProductCode 3:PartnerCode 4:Lot 5:OrderDate 6:Qty 7:flag 8:ProcessingUnitCode
                    String orderNo = comps[1];
                    String productCode = comps[2];
                    String partnerCode = comps[3];
                    String lot = comps[4];
                    int amount = Integer.parseInt(comps[6].trim());
                    String processingUnitCode = comps[8];
                    String position = viewModel.getPositionText().getValue();

                    BoxTagItem tag = new BoxTagItem(
                            data,
                            productCode,
                            orderNo,
                            partnerCode,
                            processingUnitCode,
                            lot,
                            amount,
                            position != null ? position : "");
                    listAdapter.add(tag);
                    viewModel.getBoxCount().setValue(listAdapter.getCount());
                    viewModel.getBarcodeText().setValue("");
                } catch (Exception ex) {
                    Vibrator v = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
                    v.vibrate(300);
                    AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
                    dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
                    dlgBuilder.setMessage(getString(R.string.wrong_outsourced_barcode));
                    dlgBuilder.setPositiveButton("OK", null);
                    dlgBuilder.create().show();
                }
            }
        } else {
            this.viewModel.getBarcodeText().setValue(data);
            Vibrator v = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
            v.vibrate(300);
            AlertDialog.Builder dlgBuilder = new AlertDialog.Builder(getActivity());
            dlgBuilder.setTitle("Sap vina PRODUCT MANAGER");
            dlgBuilder.setMessage(getString(R.string.wrong_outsourced_barcode));
            dlgBuilder.setPositiveButton("OK", null);
            dlgBuilder.create().show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        getActivity().registerReceiver(this.barcodeBroadcastReceiver, intentFilter);
    }

    @Override
    public void onPause() {
        super.onPause();
        getActivity().unregisterReceiver(this.barcodeBroadcastReceiver);
    }
}
