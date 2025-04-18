import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Server implements Runnable {
    private BlockingQueue<Task> tasks;
    private AtomicInteger waitingPeriod;
    private int serverId;
    private volatile boolean running = true;
    private volatile Task currentTask = null;
    private volatile int currentTaskRemainingTime = 0;
    private final AtomicBoolean isIdle = new AtomicBoolean(true);

    public Server(BlockingQueue<Task> tasks, AtomicInteger waitingPeriod, int serverId) {
        this.tasks = new LinkedBlockingQueue<>(tasks);
        this.waitingPeriod = waitingPeriod;
        this.serverId = serverId;
    }

    public void addTask(Task task) {
        try {
            tasks.put(task);
            waitingPeriod.addAndGet(task.getServiceTime());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void stop() {
        running = false;
        tasks.clear();
    }

    public void run() {
        while (running || !tasks.isEmpty() || currentTask != null) {
            try {
                if (currentTask == null || currentTaskRemainingTime <= 0) {
                    if (currentTask != null) {
                        waitingPeriod.addAndGet(-currentTask.getServiceTime());
                        currentTask = null;
                    }

                    currentTask = tasks.poll();
                    if (currentTask != null) {
                        currentTaskRemainingTime = currentTask.getServiceTime();
                    } else if (!running) {
                        break;
                    }
                }

                if (currentTask != null) {
                    Thread.sleep(1000);
                    currentTaskRemainingTime--;
                } else {
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public Task[] getTasks() {
        return tasks.toArray(new Task[0]);
    }

    public Task getCurrentTask() {
        return (currentTask != null && currentTaskRemainingTime > 0) ? currentTask : null;
    }

    public int getTasksQueueSize() {
        return tasks.size();
    }

    public AtomicInteger getWaitingPeriod() {
        return waitingPeriod;
    }

    public int getServerId() {
        return serverId;
    }

    public boolean isIdle() {
        return isIdle.get();
    }

    public boolean setIdle(boolean value) {
        return isIdle.getAndSet(value);
    }
}