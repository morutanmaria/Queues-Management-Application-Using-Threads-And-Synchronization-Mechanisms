public class Task {
    private int id;
    private int arrivalTime;
    private int serviceTime;

    Task(int id, int arrivalTime,  int serviceTime) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.serviceTime = serviceTime;
    }
    @Override
    public String toString() {
        return "ID: " + id + ", Arrival time: " + arrivalTime + ", Service time: " + serviceTime;
    }
    public int getId() {
        return id;
    }
    public int getServiceTime() {
        return serviceTime;
    }
    public int getArrivalTime() {
        return arrivalTime;
    }
}
