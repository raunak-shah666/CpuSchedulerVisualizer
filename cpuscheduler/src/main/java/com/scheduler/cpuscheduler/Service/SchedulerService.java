
package com.scheduler.cpuscheduler.Service;

import com.scheduler.cpuscheduler.Model.Process;
import com.scheduler.cpuscheduler.Model.ScheduleResult;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SchedulerService {

    public ScheduleResult schedule(List<Process> processes, String algorithm, int quantum) {
        switch (algorithm.toLowerCase()) {
            case "fcfs":
                return fcfs(processes);
            case "sjf":
                return sjf(processes);
            case "rr":
                return rr(processes, quantum);
            case "priority":
                return priority(processes);
            default:
                throw new IllegalArgumentException("Unsupported algorithm");
        }
    }

    // FCFS Scheduling
    private ScheduleResult fcfs(List<Process> processes) {
        processes.sort(Comparator.comparingInt(Process::getArrivalTime));
        List<ScheduleResult.Stage> stages = new ArrayList<>();
        List<ScheduleResult.GanttChartSlot> timeline = new ArrayList<>();
        int time = 0;
        Queue<Process> queue = new LinkedList<>(processes);

        while (!queue.isEmpty()) {
            Process p = queue.poll();
            if (time < p.getArrivalTime()) time = p.getArrivalTime();
            stages.add(stageSnapshot(time, p.getId(), queue));
            timeline.add(slot(time, time + p.getBurstTime(), p.getId()));
            time += p.getBurstTime();
            stages.add(stageSnapshot(time, null, queue));
        }
        ScheduleResult result = new ScheduleResult();
        result.setStages(stages);
        result.setTimeline(timeline);
        return result;
    }

    // SJF Scheduling
    private ScheduleResult sjf(List<Process> processes) {
        processes.sort(Comparator.comparingInt(Process::getArrivalTime));
        List<ScheduleResult.Stage> stages = new ArrayList<>();
        List<ScheduleResult.GanttChartSlot> timeline = new ArrayList<>();
        int time = 0;
        List<Process> ready = new ArrayList<>();
        List<Process> all = new ArrayList<>(processes);
        while (!all.isEmpty() || !ready.isEmpty()) {
            for (Iterator<Process> it = all.iterator(); it.hasNext(); ) {
                Process p = it.next();
                if (p.getArrivalTime() <= time) {
                    ready.add(p);
                    it.remove();
                }
            }
            if (ready.isEmpty()) {
                time++;
                continue;
            }
            ready.sort(Comparator.comparingInt(Process::getBurstTime));
            Process p = ready.remove(0);
            stages.add(stageSnapshot(time, p.getId(), ready));
            timeline.add(slot(time, time + p.getBurstTime(), p.getId()));
            time += p.getBurstTime();
            stages.add(stageSnapshot(time, null, ready));
        }
        ScheduleResult result = new ScheduleResult();
        result.setStages(stages);
        result.setTimeline(timeline);
        return result;
    }

    // RR Scheduling
    private ScheduleResult rr(List<Process> processes, int quantum) {
        processes.sort(Comparator.comparingInt(Process::getArrivalTime));
        List<ScheduleResult.Stage> stages = new ArrayList<>();
        List<ScheduleResult.GanttChartSlot> timeline = new ArrayList<>();
        Queue<Process> ready = new LinkedList<>();
        Map<String, Integer> remaining = new HashMap<>();
        int time = 0, index = 0;
        for (Process p : processes) remaining.put(p.getId(), p.getBurstTime());
        while (index < processes.size() || !ready.isEmpty()) {
            while (index < processes.size() && processes.get(index).getArrivalTime() <= time) {
                ready.offer(processes.get(index++));
            }
            if (ready.isEmpty()) {
                time++;
                continue;
            }
            Process p = ready.poll();
            int rem = remaining.get(p.getId());
            int run = Math.min(rem, quantum);
            stages.add(stageSnapshot(time, p.getId(), ready));
            timeline.add(slot(time, time + run, p.getId()));
            time += run;
            remaining.put(p.getId(), rem - run);
            stages.add(stageSnapshot(time, null, ready));
            if (remaining.get(p.getId()) > 0) {
                while (index < processes.size() && processes.get(index).getArrivalTime() <= time) {
                    ready.offer(processes.get(index++));
                }
                ready.offer(p);
            }
        }
        ScheduleResult result = new ScheduleResult();
        result.setStages(stages);
        result.setTimeline(timeline);
        return result;
    }

    // Priority Scheduling (non-preemptive)
    private ScheduleResult priority(List<Process> processes) {
        processes.sort(Comparator.comparingInt(Process::getArrivalTime));
        List<ScheduleResult.Stage> stages = new ArrayList<>();
        List<ScheduleResult.GanttChartSlot> timeline = new ArrayList<>();
        int time = 0;
        List<Process> ready = new ArrayList<>();
        List<Process> all = new ArrayList<>(processes);
        while (!all.isEmpty() || !ready.isEmpty()) {
            for (Iterator<Process> it = all.iterator(); it.hasNext(); ) {
                Process p = it.next();
                if (p.getArrivalTime() <= time) {
                    ready.add(p);
                    it.remove();
                }
            }
            if (ready.isEmpty()) {
                time++;
                continue;
            }
            ready.sort(Comparator.comparingInt(Process::getPriority));
            Process p = ready.remove(0);
            stages.add(stageSnapshot(time, p.getId(), ready));
            timeline.add(slot(time, time + p.getBurstTime(), p.getId()));
            time += p.getBurstTime();
            stages.add(stageSnapshot(time, null, ready));
        }
        ScheduleResult result = new ScheduleResult();
        result.setStages(stages);
        result.setTimeline(timeline);
        return result;
    }

    private ScheduleResult.Stage stageSnapshot(int time, String running, Queue<Process> queue) {
        ScheduleResult.Stage stage = new ScheduleResult.Stage();
        stage.time = time;
        stage.runningProcess = running;
        stage.readyQueue = new ArrayList<>();
        for (Process p : queue) stage.readyQueue.add(p.getId());
        return stage;
    }

    private ScheduleResult.Stage stageSnapshot(int time, String running, List<Process> queue) {
        ScheduleResult.Stage stage = new ScheduleResult.Stage();
        stage.time = time;
        stage.runningProcess = running;
        stage.readyQueue = new ArrayList<>();
        for (Process p : queue) stage.readyQueue.add(p.getId());
        return stage;
    }

    private ScheduleResult.GanttChartSlot slot(int start, int end, String process) {
        ScheduleResult.GanttChartSlot slot = new ScheduleResult.GanttChartSlot();
        slot.start = start;
        slot.end = end;
        slot.process = process;
        return slot;
    }
}
