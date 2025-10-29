package ProcessScheduler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.concurrent.TimeUnit;
import java.io.InputStreamReader;
/**
 * CPU Thread. Runs a python script from a given PCB.
 *
 */
public class CPU extends Thread {

    private ProcessControlBlock PCB;
    private EventLog log;
    private Scheduler scheduler;
    private long quantum = 0;
    private boolean running = false;

    public CPU(ProcessControlBlock PCB, EventLog log, Scheduler scheduler) {
        this.PCB = PCB;
        this.log = log;
        this.scheduler = scheduler;
    }
    //done
    public void setTimeQuantum(long quantum) {
        this.quantum = quantum;
    }
	/**
	 * Run method - Runs a python process when called.
	 * use ProcessBuilder to run a Python process
	 * You should put the current CPU thread to sleep for the time the python script
	 * should run for.
	 * and wait until python script is completed (use waitFor())
	 * store the output of Python script in PCB
	 * record the total execution time
	 * set the state to be 'terminated'
	 * record the number of context switches
	 * Save the PCB output in the EventLog (e.g., P01: Complete, Context Switches:
	 * 0, Output: Sum is 9)
	 * 
	 */
    public void run() {
        running = true;

        String scriptPath = PCB.getProcessPath();
        long burstTime = PCB.getCPUBurstTime();
        long timeToRun;

        if (scheduler.getAlgorithm().equalsIgnoreCase("RR")) {
            if (scheduler.getQuantum() <= 0) {
                timeToRun = burstTime;
                PCB.setCPUBurstTime(0);
            } else if (burstTime > scheduler.getQuantum()) {
                timeToRun = scheduler.getQuantum();
                PCB.setCPUBurstTime(burstTime - scheduler.getQuantum());
                PCB.addContextSwitch();
            } else {
                timeToRun = burstTime;
                PCB.setCPUBurstTime(0);
            }
        } else {
            timeToRun = burstTime;
            PCB.setCPUBurstTime(0);
        }

        try {
            ProcessBuilder pb = new ProcessBuilder("/usr/bin/python3", scriptPath);
            Process process = pb.start();

            Thread.sleep(timeToRun); // simulate CPU work

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line);
            }

            // Ensure process completes, or kill if over-quantum
            if (scheduler.getAlgorithm().equalsIgnoreCase("RR") && scheduler.getQuantum() > 0) {
                if (!process.waitFor(timeToRun, TimeUnit.MILLISECONDS)) {
                    process.destroy();
                }
            } else {
                process.waitFor();
            }

            PCB.setPCBResult(output.toString());
            PCB.setExecutionTime();

            if (PCB.getCPUBurstTime() == 0) {
                PCB.setState("terminated");
                log.add(PCB.getPID() + ": Complete, Context Switches: " +
                        PCB.getContextSwitches() + ", Output: " + PCB.getPCBResult());
            } else {
                PCB.setState("ready");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        running = false;
    }


	public ProcessControlBlock getPCB() {
		return this.PCB;
	}

	public boolean getRunning() {
		return this.running;
	}

}
