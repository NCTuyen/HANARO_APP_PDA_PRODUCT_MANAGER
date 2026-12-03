package com.samsong.app.product.model;

public class BoxTagItem {

    private String scanData;
    private String partNo;
    private String orderID;
    private String manufactureCode;
    private String poNo;
    private String lot;
    private int amount;
    private String position;

    public BoxTagItem(String scanData, String partNo, String orderID, String manufactureCode, String poNo, String lot, int amount) {
        this.scanData = scanData;
        this.partNo = partNo;
        this.orderID = orderID;
        this.manufactureCode = manufactureCode;

        this.poNo = poNo;
        this.lot = lot;
        this.amount = amount;
    }

    public BoxTagItem(String scanData, String partNo, String orderID, String manufactureCode, String poNo, String lot, int amount, String position) {
        this(scanData, partNo, orderID, manufactureCode, poNo, lot, amount);
        this.position = position;
    }

    public String getScanData() {
        return scanData;
    }

    public String getPartNo() {
        return partNo;
    }

    public String getOrderID() {
        return orderID;
    }

    public String getManufactureCode() {
        return manufactureCode;
    }



    public String getPONo() {
        return poNo;
    }

    public String getLot() {
        return lot;
    }

    public int getAmount() {
        return amount;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

}
