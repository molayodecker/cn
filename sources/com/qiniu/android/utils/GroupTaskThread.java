package com.qiniu.android.utils;

import java.util.ArrayList;

/* loaded from: classes2.dex */
public class GroupTaskThread extends Thread {
    public final GroupTaskCompleteHandler completeHandler;
    private ArrayList<GroupTask> tasks = new ArrayList<>();

    public interface GroupTaskCompleteHandler {
        void complete();
    }

    public GroupTaskThread(GroupTaskCompleteHandler completeHandler) {
        this.completeHandler = completeHandler;
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        super.run();
        while (!isInterrupted()) {
            synchronized (this) {
                if (isAllTasksCompleted()) {
                    completeAction();
                    return;
                }
            }
            GroupTask task = getNextWaitingTask();
            if (task != null) {
                task.state = GroupTask.State.Running;
                task.run(task);
            } else {
                try {
                    sleep(100L);
                } catch (InterruptedException e) {
                }
            }
        }
    }

    public void addTask(GroupTask task) {
        synchronized (this) {
            if (!isAllTasksCompleted()) {
                this.tasks.add(task);
            }
        }
    }

    private GroupTask getNextWaitingTask() {
        for (int i = 0; i < this.tasks.size(); i++) {
            GroupTask taskP = this.tasks.get(i);
            if (taskP.state == GroupTask.State.Waiting) {
                return taskP;
            }
        }
        return null;
    }

    private boolean isAllTasksCompleted() {
        if (this.tasks.size() == 0) {
            return false;
        }
        for (int i = 0; i < this.tasks.size(); i++) {
            GroupTask task = this.tasks.get(i);
            if (task.state != GroupTask.State.Complete) {
                return false;
            }
        }
        return true;
    }

    private void completeAction() {
        GroupTaskCompleteHandler groupTaskCompleteHandler = this.completeHandler;
        if (groupTaskCompleteHandler != null) {
            groupTaskCompleteHandler.complete();
        }
    }

    public static abstract class GroupTask {
        public final String id;
        protected State state;

        protected enum State {
            Waiting,
            Running,
            Complete
        }

        public abstract void run(GroupTask groupTask);

        public GroupTask() {
            this.state = State.Waiting;
            this.id = null;
        }

        public GroupTask(String id) {
            this.state = State.Waiting;
            this.id = id;
        }

        public void taskComplete() {
            this.state = State.Complete;
        }
    }
}
