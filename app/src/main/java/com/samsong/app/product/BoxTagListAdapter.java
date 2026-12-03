package com.samsong.app.product;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.samsong.app.product.model.BoxTagItem;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


public class BoxTagListAdapter extends ArrayAdapter<BoxTagItem> {

    private final Context ctx;
    private final List<BoxTagItem> values;
    private NumberFormat fmt;

    public BoxTagListAdapter(Context c, List<BoxTagItem> values) {
        super(c, R.layout.buffer_list_item,values);

        this.ctx = c;
        this.values = values;

        this.fmt = new DecimalFormat();
    }


    public boolean contains(String data){
        boolean exists = false;

        for(BoxTagItem item : values){
            if(item.getScanData().equals(data)){
                exists = true;
                break;
            }
        }

        return exists;
    }


    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) this.ctx
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);


        View rowView = inflater.inflate(R.layout.buffer_list_item, parent, false);


        BoxTagItem item = values.get(position);

        if(item!=null){

            TextView orderID = (TextView)rowView.findViewById(R.id.tx_order);

            TextView code = (TextView)rowView.findViewById(R.id.tx_item);
            TextView lot = (TextView)rowView.findViewById(R.id.tx_lot);
            TextView amount = (TextView)rowView.findViewById(R.id.tx_amount);
            //TextView manufacture = (TextView)rowView.findViewById(R.id.tx_maker);
            TextView poNo = (TextView)rowView.findViewById(R.id.tx_po);


            orderID.setText(item.getOrderID());
            code.setText(item.getPartNo());
            lot.setText(item.getLot());
            amount.setText(fmt.format(item.getAmount()));
            //manufacture.setText(item.getManufactureCode());
            poNo.setText(item.getPONo());

        }







        return rowView;
        //return super.getView(position, convertView, parent);
    }
}
