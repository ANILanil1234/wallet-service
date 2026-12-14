package com.wallet;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.*;

public class ConcurrentTransferTest implements Runnable{
    public void run()
    {
        TransferDAO tf=new TransferDAO();
        tf.transferMoney(1,2,new BigDecimal("10"));
    }
    public static void main(String[] args) {
        ExecutorService executor=Executors.newFixedThreadPool(100);
        ConcurrentTransferTest t=new ConcurrentTransferTest();
        List<Future<?>> l=new ArrayList<>();
        for(int i=1;i<=100;i++)
        {
            l.add(executor.submit(t));
        }
        executor.shutdown();
    }
}
