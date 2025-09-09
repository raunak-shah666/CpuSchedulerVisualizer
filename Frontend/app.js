let processes = [];

function addProcess() {
    const pid = document.getElementById('pid').value.trim();
    const arrival = Number(document.getElementById('arrival').value);
    const burst = Number(document.getElementById('burst').value);
    const algorithm = document.getElementById('algorithm').value;
    let priority = 1;
    if (algorithm === 'priority') {
        priority = Number(document.getElementById('priority').value);
        if (isNaN(priority) || priority < 1) {
            alert('Invalid priority!');
            return;
        }
    }

    if (!pid || isNaN(arrival) || isNaN(burst) || arrival < 0 || burst <= 0) {
        alert('Invalid input!');
        return;
    }
    processes.push({ id: pid, arrivalTime: arrival, burstTime: burst, priority: priority });
    renderProcessList();
    document.getElementById('processForm').reset();
}

function renderProcessList() {
    const list = document.getElementById('processList');
    list.innerHTML = '';
    processes.forEach((p, i) => {
        const li = document.createElement('li');
        li.textContent = `ID: ${p.id}, Arrival: ${p.arrivalTime}, Burst: ${p.burstTime}` + (p.priority !== undefined ? `, Priority: ${p.priority}` : '');
        const del = document.createElement('button');
        del.textContent = "Remove";
        del.onclick = () => { processes.splice(i, 1); renderProcessList(); }
        li.appendChild(del);
        list.appendChild(li);
    });
}

function toggleInputs() {
    const algo = document.getElementById('algorithm').value;
    document.getElementById('quantumLabel').style.display = (algo === 'rr') ? 'inline' : 'none';
    document.getElementById('priorityLabel').style.display = (algo === 'priority') ? 'inline' : 'none';
}

async function runSchedule() {
    if (processes.length === 0) {
        alert('Add at least one process!');
        return;
    }
    const algorithm = document.getElementById('algorithm').value;
    const quantum = Number(document.getElementById('quantum').value);

    const response = await fetch('http://localhost:8080/api/schedule', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ processes, algorithm, quantum })
    });

    if (!response.ok) {
        alert('Error running scheduler');
        return;
    }
    const result = await response.json();
    renderGantt(result.timeline);
    renderStages(result.stages);
}

function renderGantt(timeline) {
    const chart = document.getElementById('ganttChart');
    chart.innerHTML = '';
    timeline.forEach(slot => {
        const div = document.createElement('div');
        div.className = 'gantt-slot';
        div.innerHTML = `<span>${slot.process}</span>
                        <div class="time">${slot.start} - ${slot.end}</div>`;
        chart.appendChild(div);
    });
}

function renderStages(stages) {
    const stagesDiv = document.getElementById('stages');
    stagesDiv.innerHTML = '';
    stages.forEach((stage, i) => {
        const div = document.createElement('div');
        div.className = 'stage';
        div.innerHTML = `<div class="stage-title">Time: ${stage.time}</div>
                         <div>Running: ${stage.runningProcess || 'Idle'}</div>
                         <div class="ready-queue">Ready Queue: ${stage.readyQueue.join(', ') || 'Empty'}</div>`;
        stagesDiv.appendChild(div);
    });
}

toggleInputs();