public class Main {
    public static void main(String[] args) {
        SimulationManager sim = new SimulationManager();
        Thread simulationThread = new Thread(sim);
        simulationThread.start();
    }
}
