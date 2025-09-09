
package com.scheduler.cpuscheduler.Model;

import java.util.List;

public class ScheduleResult {
    private List<Stage> stages;
    private List<GanttChartSlot> timeline;

    public static class Stage {
        public int time;
        public String runningProcess;
        public List<String> readyQueue;
    }

    public static class GanttChartSlot {
        public int start;
        public int end;
        public String process;
    }

    // Getters and setters
    public List<Stage> getStages() { return stages; }
    public void setStages(List<Stage> stages) { this.stages = stages; }
    public List<GanttChartSlot> getTimeline() { return timeline; }
    public void setTimeline(List<GanttChartSlot> timeline) { this.timeline = timeline; }
}