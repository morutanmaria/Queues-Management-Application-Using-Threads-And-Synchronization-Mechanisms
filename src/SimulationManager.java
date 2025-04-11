import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class SimulationManager implements Runnable {

    public int timeLimit = 20;
    public int maxProcessingTime = 10;
    public int minProcessingTime = 2;
    public int numberOfServers = 2;
    public int numberOfClients = 10;
    public SelectionPolicy selectionPolicy = SelectionPolicy.SHORTEST_QUEUE;

    private Scheduler scheduler;
    private List<Task> generatedTasks;

    public SimulationManager() {
        scheduler = new Scheduler(numberOfServers, numberOfClients);
        scheduler.changeStrategy(selectionPolicy);

        generateNRandomTasks();
    }

    private void generateNRandomTasks() {
        generatedTasks = new ArrayList<>();
        Random rand = new Random();

        for (int i = 0; i < numberOfClients; i++) {
            int arrivalTime = rand.nextInt(timeLimit);
            int serviceTime = minProcessingTime + rand.nextInt(maxProcessingTime - minProcessingTime + 1);
            Task t = new Task(i + 1, arrivalTime, serviceTime);
            generatedTasks.add(t);
        }

        Collections.sort(generatedTasks, Comparator.comparingInt(Task::getArrivalTime));
    }

    @Override
    public void run() {
        int currentTime = 0;
        System.out.println("Simulation started...\n");

        while (currentTime < timeLimit || !generatedTasks.isEmpty()) {
            System.out.println("Time: " + currentTime);

            List<Task> toDispatch = new ArrayList<>();
            for (Task task : generatedTasks) {
                if (task.getArrivalTime() == currentTime) {
                    scheduler.dispatchTask(task);
                    toDispatch.add(task);
                }
            }
            generatedTasks.removeAll(toDispatch);

            for (Server server : scheduler.getServers()) {
                System.out.print("Server " + server.getServerId() + ": ");

                Task currentTask = server.getCurrentTask();
                Task[] queue = server.getTasks();

                if (currentTask == null && queue.length == 0) {
                    System.out.println("idle");
                } else {
                    if (currentTask != null) {
                        System.out.print("Serving " + currentTask + " ");
                    }
                    for (Task t : queue) {
                        System.out.print(t + " ");
                    }
                    System.out.println();
                }
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            currentTime++;
        }

        System.out.println("\nSimulation ended.");
        for (Server server : scheduler.getServers()) {
            server.stop();
        }
    }
}

