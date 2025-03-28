import java.util.List;

public class SimulationManager implements Runnable {
    public int timeLimit=100;
    public int maxProcessingTime=10;
    public int minProcessingTime=2;
    public int numberOfServers=3;
    public int numberOfClients=100;
    public SelectionPolicy selectionPolicy = SelectionPolicy.SHORTEST_TIME;

    private Scheduler scheduler;
    private SimulationFrame frame;
    private List<Task> generatedTasks;

    public SimulationManager() {

    }
    public void generateNRandomTasks(){

    }
    @Override
    public void run() {
        int currentTime=0;
        while(currentTime<timeLimit){


            currentTime++;
        }
    }

}
