import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(GUI::new);
        //test1
       /* SimulationManager sim1 = new SimulationManager(4, 2, 60, 2, 30, 2, 4);
        Thread simulationThread = new Thread(sim1);
        simulationThread.start();*/

        //test2
        /*SimulationManager sim2 = new SimulationManager(50,5,60,2,40,1,7);
        Thread simulationThread = new Thread(sim2);
        simulationThread.start();*/

        //test3
       /* SimulationManager sim3 = new SimulationManager(1000,20,200,10,100,3,9);
        Thread simulationThread = new Thread(sim3);
        simulationThread.start();
        try {
            simulationThread.join();
            System.out.println("Simulation completed.");
        } catch (InterruptedException e) {
            System.err.println("Simulation was interrupted.");
            Thread.currentThread().interrupt();
        }*/
    }

}
