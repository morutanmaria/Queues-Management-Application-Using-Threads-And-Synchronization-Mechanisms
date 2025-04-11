import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Server implements Runnable {
    private BlockingQueue<Task> tasks;
    private AtomicInteger waitingPeriod;
    private int serverId;
    private volatile boolean running = true;
    private volatile Task currentTask = null;

    public Server(BlockingQueue<Task> tasks, AtomicInteger waitingPeriod, int serverId) {
        this.tasks = new LinkedBlockingQueue<>(tasks);
        this.waitingPeriod = waitingPeriod;
        this.serverId = serverId;
    }

    public void addTask(Task task) {
        try {
            tasks.put(task);
            waitingPeriod.addAndGet(task.getServiceTime());
            System.out.println("[Server " + serverId + "] Added task " + task);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void stop() {
        running = false;
    }

    public void run() {
        while (running || !tasks.isEmpty()) {
            try {
                Task task = tasks.take();
                if (task.getId() == -1) break;

                currentTask = task;
                System.out.println("[Server " + serverId + "] Serving " + task);
                Thread.sleep(task.getServiceTime() * 1000);
                waitingPeriod.addAndGet(-task.getServiceTime());
                currentTask = null;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("[Server " + serverId + "] stopped.");
    }

    public Task[] getTasks() {
        return tasks.toArray(new Task[0]);
    }
    public Task getCurrentTask() {
        return currentTask;
    }

    public AtomicInteger getWaitingPeriod() {
        return waitingPeriod;
    }

    public int getServerId() {
        return serverId;
    }
}
