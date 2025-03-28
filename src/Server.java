import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Server implements Runnable{
    private BlockingQueue<Task> tasks;
    private AtomicInteger waitingPeriod;

    public Server(BlockingQueue<Task> tasks, AtomicInteger waitingPeriod) {

    }
    public void addTask(Task task) {

    }
    public void run(){
        while(true){

        }
    }
    public Task[] getTasks(){
        return new Task[0];
    }
}
