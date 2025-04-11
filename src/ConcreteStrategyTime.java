import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcreteStrategyTime implements Strategy {
    @Override
    public void addTask(List<Server> servers, Task t){
        Server desiredServer = servers.get(0);
        AtomicInteger minTime = desiredServer.getWaitingPeriod();

        for(Server server : servers){
            if(server.getWaitingPeriod().get() < minTime.get()){
                desiredServer = server;
                minTime = server.getWaitingPeriod();
            }
        }
        desiredServer.addTask(t);
        System.out.println("StrategyTime task" + t + " added to server ID: " + desiredServer.getServerId());
    }


}
