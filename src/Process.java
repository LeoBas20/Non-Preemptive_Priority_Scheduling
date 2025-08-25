class Process {
    int id, arrivalTime, burstTime, priority, completionTime, turnAroundTime, waitingTime;

    public Process(int id, int arrivalTime, int burstTime, int priority) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
    }
}