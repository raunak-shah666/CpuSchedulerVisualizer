
package com.scheduler.cpuscheduler.Controller;

import com.scheduler.cpuscheduler.Model.Process;
import com.scheduler.cpuscheduler.Model.ScheduleResult;
import com.scheduler.cpuscheduler.Service.SchedulerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
@CrossOrigin
public class SchedulerController {

    @Autowired
    private SchedulerService schedulerService;

    @PostMapping
    public ScheduleResult schedule(@RequestBody ScheduleRequest request) {
        return schedulerService.schedule(
                request.getProcesses(),
                request.getAlgorithm(),
                request.getQuantum()
        );
    }

    public static class ScheduleRequest {
        private List<Process> processes;
        private String algorithm;
        private int quantum;

        // getters and setters
        public List<Process> getProcesses() { return processes; }
        public void setProcesses(List<Process> processes) { this.processes = processes; }
        public String getAlgorithm() { return algorithm; }
        public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
        public int getQuantum() { return quantum; }
        public void setQuantum(int quantum) { this.quantum = quantum; }
    }
}