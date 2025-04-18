import java.util.List;

public class ConcreteStrategyQueue implements Strategy {
    @Override
    public void addTask(List<Server> servers, Task t) {
        Server bestServer = null;
        int minQueueSize = Integer.MAX_VALUE;

        for (Server server : servers) {
            synchronized (server) {
                if (server.isIdle()) {
                    server.setIdle(false);
                    bestServer = server;
                    break;
                }
            }
        }

        if (bestServer == null) {
            for (Server server : servers) {
                synchronized (server) {
                    int queueSize = server.getTasksQueueSize();
                    if (queueSize < minQueueSize) {
                        minQueueSize = queueSize;
                        bestServer = server;
                    }
                }
            }
        }

        if (bestServer != null) {
            bestServer.addTask(t);
        }
    }
}