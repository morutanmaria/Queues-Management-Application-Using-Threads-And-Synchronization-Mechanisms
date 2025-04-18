import javax.swing.*;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class SimulationManager implements Runnable {

    public int timeLimit;
    public int maxProcessingTime;
    public int minProcessingTime;
    public int numberOfServers;
    public int numberOfClients;
    public int minArrivalTime;
    public int maxArrivalTime;
    public SelectionPolicy selectionPolicy;

    private Scheduler scheduler;
    private List<Task> generatedTasks;
    private JTextArea logArea;
    private volatile boolean running = true;
    private PrintWriter logFileWriter;

    public SimulationManager(int numberOfClients, int numberOfServers, int timeLimit, int minArrivalTime, int maxArrivalTime, int minProcessingTime, int maxProcessingTime) {
        this.numberOfClients = numberOfClients;
        this.numberOfServers = numberOfServers;
        this.timeLimit = timeLimit;
        this.minArrivalTime = minArrivalTime;
        this.maxArrivalTime = maxArrivalTime;
        this.minProcessingTime = minProcessingTime;
        this.maxProcessingTime = maxProcessingTime;

        scheduler = new Scheduler(numberOfServers, numberOfClients);
        scheduler.changeStrategy(selectionPolicy);
        generateNRandomTasks();
        try {
            logFileWriter = new PrintWriter(new BufferedWriter(new FileWriter("simulation_log.txt")));
            logFileWriter.println("Parameters: Clients=" + numberOfClients +
                    ", Servers=" + numberOfServers +
                    ", TimeLimit=" + timeLimit);
        } catch (IOException e) {
            System.err.println("Error creating log file: " + e.getMessage());
        }
    }

    private void generateNRandomTasks() {
        generatedTasks = new ArrayList<>();
        Random rand = new Random();

        for (int i = 0; i < numberOfClients; i++) {
            int arrivalTime = minArrivalTime + rand.nextInt(maxArrivalTime - minArrivalTime + 1);
            int serviceTime = minProcessingTime + rand.nextInt(maxProcessingTime - minProcessingTime + 1);
            Task t = new Task(i + 1, arrivalTime, serviceTime);
            generatedTasks.add(t);
        }

        Collections.sort(generatedTasks, Comparator.comparingInt(Task::getArrivalTime));
    }

    @Override
    public void run() {
        try {
            log("Simulation started...\n");

            int currentTime = 0;
            while (running && (currentTime < timeLimit || !generatedTasks.isEmpty())) {
                String timeLog = "Time: " + currentTime;
                log(timeLog);

                List<Task> toDispatch = new ArrayList<>();
                for (Task task : generatedTasks) {
                    if (task.getArrivalTime() == currentTime) {
                        scheduler.dispatchTask(task);
                        String taskLog = "New task: " + task;
                        log(taskLog);
                        toDispatch.add(task);
                    }
                }
                generatedTasks.removeAll(toDispatch);

                for (Server server : scheduler.getServers()) {
                    logServerStatus(server);
                }

                Thread.sleep(1000);
                currentTime++;
            }

            String endMessage = running ? "\nSimulation completed successfully." :
                    "\nSimulation stopped by user.";
            log(endMessage);

        } catch (InterruptedException e) {
            log("\nSimulation interrupted");
        } finally {
            if (logFileWriter != null) {
                logFileWriter.close();
            }
            for (Server server : scheduler.getServers()) {
                server.stop();
            }
        }
    }

    private void log(String message) {
        if (logArea != null) {
            SwingUtilities.invokeLater(() -> {
                logArea.append(message + "\n");
                logArea.setCaretPosition(logArea.getDocument().getLength());
            });
        }
        if (logFileWriter != null) {
            logFileWriter.println(message);
        }
        System.out.println(message);
    }

    private void logServerStatus(Server server) {
        StringBuilder sb = new StringBuilder();
        sb.append("Server ").append(server.getServerId()).append(": ");

        Task current = server.getCurrentTask();
        if (current != null) {
            sb.append("[Serving ").append(current).append("] ");
        }

        Task[] queue = server.getTasks();
        if (queue.length > 0) {
            sb.append("[Queued: ");
            for (Task t : queue) {
                sb.append("ID: ").append(t.getId()).append(" (Service: ").append(t.getServiceTime()).append("), ");
            }
            sb.setLength(sb.length() - 2);
            sb.append("]");
        }

        if (current == null && queue.length == 0) {
            sb.append("idle");
        }

        log(sb.toString());
    }
    public void setLogArea(JTextArea logArea) {
        this.logArea = logArea;
    }

    public void setSelectionPolicy(SelectionPolicy policy) {
        this.selectionPolicy = policy;
        scheduler.changeStrategy(policy);
    }

    public void stopSimulation() {
        this.running = false;
    }
}
