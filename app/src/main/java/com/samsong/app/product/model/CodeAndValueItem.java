package com.samsong.app.product.model;

public class CodeAndValueItem {

    private String code;
    private String value;

    public CodeAndValueItem(String code,String value){
        this.code = code;
        this.value = value;
    }

    public void setCode(String code){
        this.code = code;
    }

    public String getCode(){
        return this.code;
    }

    public void setValue(String value){
        this.value = value;
    }

    public String getValue(){
        return this.value;
    }

    @Override
    public String toString(){
        return this.value;
    }
}
