
package com.scheduler.cpuscheduler.Model;

public class Process {
    private String id;
    private int arrivalTime;
    private int burstTime;
    private int priority; // For priority scheduling

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(int arrivalTime) { this.arrivalTime = arrivalTime; }
    public int getBurstTime() { return burstTime; }
    public void setBurstTime(int burstTime) { this.burstTime = burstTime; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
}
