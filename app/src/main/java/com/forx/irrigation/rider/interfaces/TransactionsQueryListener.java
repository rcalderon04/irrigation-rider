package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.models.TransactionItem;

import java.util.ArrayList;

public interface TransactionsQueryListener {

    void onTransactionsQueryComplete(ArrayList<TransactionItem> transactions);

}