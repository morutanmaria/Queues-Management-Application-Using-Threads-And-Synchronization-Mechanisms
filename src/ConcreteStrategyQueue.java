import java.util.List;

public class ConcreteStrategyQueue implements Strategy{
    @Override
    public void addTask(List<Server> servers, Task t){
        Server desiredServer = servers.get(0);
        int minSize = desiredServer.getTasks().length;

        for(Server server : servers){
            if(server.getTasks().length < minSize){
                desiredServer = server;
                minSize = desiredServer.getTasks().length;
            }
        }

        desiredServer.addTask(t);
        System.out.println("StrategyQueue task" + t + " added to server ID: " + desiredServer.getServerId());
    }
}
