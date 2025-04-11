import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Scheduler {
    private List<Server> servers;
    private int maxNoServers;
    private int maxTasksPerServer;
    private Strategy strategy;

    public Scheduler(int maxNoServers, int maxTasksPerServer) {
        setMaxNoServers(maxNoServers);
        setMaxTasksPerServer(maxTasksPerServer);
        this.servers = new ArrayList<Server>();

        for(int i = 0; i < maxNoServers; i++){
            BlockingQueue<Task> task = new ArrayBlockingQueue<Task>(maxTasksPerServer);
            AtomicInteger waitingPeriod = new AtomicInteger(0);
            Server server=new Server(task, waitingPeriod, i);
            servers.add(server);
            new Thread(server).start();
        }
        this.strategy = new ConcreteStrategyQueue();

    }
    public void changeStrategy(SelectionPolicy policy) {
        if(policy == SelectionPolicy.SHORTEST_QUEUE){
            strategy = new ConcreteStrategyQueue();
        }
        if(policy == SelectionPolicy.SHORTEST_TIME){
            strategy = new ConcreteStrategyTime();
        }
    }
    public void dispatchTask(Task t) {
        strategy.addTask(servers, t);
    }
    public List<Server> getServers() {
        return servers;
    }
    public void setMaxNoServers(int maxNoServers) {
        this.maxNoServers = maxNoServers;
    }
    public void setMaxTasksPerServer(int maxTasksPerServer) {
        this.maxTasksPerServer = maxTasksPerServer;
    }
}
