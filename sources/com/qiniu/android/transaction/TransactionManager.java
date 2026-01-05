package com.qiniu.android.transaction;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentLinkedQueue;

/* loaded from: classes2.dex */
public class TransactionManager {
    private static final TransactionManager transactionManager = new TransactionManager();
    private Timer timer;
    private ConcurrentLinkedQueue<Transaction> transactionList = new ConcurrentLinkedQueue<>();
    private long time = 0;

    private TransactionManager() {
    }

    public static TransactionManager getInstance() {
        return transactionManager;
    }

    public ArrayList<Transaction> transactionsForName(String name) {
        ArrayList<Transaction> arrayList = new ArrayList<>();
        Iterator<Transaction> it = this.transactionList.iterator();
        while (it.hasNext()) {
            Transaction transaction = it.next();
            if ((name == null && transaction.name == null) || (name != null && transaction.name != null && transaction.name.equals(name))) {
                arrayList.add(transaction);
            }
        }
        return arrayList;
    }

    public boolean existTransactionsForName(String name) {
        Iterator<Transaction> it = this.transactionList.iterator();
        while (it.hasNext()) {
            Transaction transaction = it.next();
            if ((name == null && transaction.name == null) || (name != null && transaction.name != null && transaction.name.equals(name))) {
                return true;
            }
        }
        return false;
    }

    public void addTransaction(Transaction transaction) {
        if (transaction == null) {
            return;
        }
        this.transactionList.add(transaction);
        createTimer();
    }

    public void removeTransaction(Transaction transaction) {
        if (transaction == null) {
            return;
        }
        this.transactionList.remove(transaction);
    }

    public synchronized void performTransaction(Transaction transaction) {
        if (transaction == null) {
            return;
        }
        if (!this.transactionList.contains(transaction)) {
            this.transactionList.add(transaction);
        }
        transaction.actionTime = this.time;
    }

    public synchronized void destroyResource() {
        invalidateTimer();
        this.transactionList.clear();
    }

    private void handleAllTransaction() {
        Iterator<Transaction> it = this.transactionList.iterator();
        while (it.hasNext()) {
            Transaction transaction = it.next();
            handleTransaction(transaction);
            if (transaction.maybeCompleted(this.time)) {
                removeTransaction(transaction);
            }
        }
    }

    private void handleTransaction(Transaction transaction) {
        transaction.handleAction(this.time);
    }

    private synchronized void createTimer() {
        if (this.timer != null) {
            return;
        }
        Timer timer = new Timer();
        this.timer = timer;
        timer.schedule(new TimerTask() { // from class: com.qiniu.android.transaction.TransactionManager.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                TransactionManager.this.timerAction();
            }
        }, 0L, 1000L);
    }

    private void invalidateTimer() {
        this.timer.cancel();
        this.timer = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void timerAction() {
        this.time++;
        handleAllTransaction();
    }

    public static class Transaction {
        private static int TransactionTypeNormal = 0;
        private static int TransactionTypeTime = 1;
        public final Runnable actionHandler;
        private long actionTime;
        public final int after;
        private final int interval;
        public final String name;
        private final int type;

        public Transaction(String name, int after, Runnable actionHandler) {
            this.type = TransactionTypeNormal;
            this.name = name;
            this.after = after;
            this.interval = 0;
            this.actionHandler = actionHandler;
        }

        public Transaction(String name, int after, int interval, Runnable actionHandler) {
            this.type = TransactionTypeTime;
            this.name = name;
            this.after = after;
            this.interval = interval;
            this.actionHandler = actionHandler;
        }

        private boolean shouldAction(long time) {
            return time >= this.actionTime;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean maybeCompleted(long time) {
            return shouldAction(time) && this.type == TransactionTypeNormal;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void handleAction(long time) {
            if (!shouldAction(time)) {
                return;
            }
            Runnable runnable = this.actionHandler;
            if (runnable != null) {
                runnable.run();
            }
            int i = this.type;
            if (i == TransactionTypeNormal) {
                this.actionTime = 0L;
            } else if (i == TransactionTypeTime) {
                this.actionTime = this.interval + time;
            }
        }
    }
}
