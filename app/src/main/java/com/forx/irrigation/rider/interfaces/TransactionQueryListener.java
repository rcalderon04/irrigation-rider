package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.models.TransactionItem;

public interface TransactionQueryListener {

    void onTransactionQueryComplete(TransactionItem transaction);

}