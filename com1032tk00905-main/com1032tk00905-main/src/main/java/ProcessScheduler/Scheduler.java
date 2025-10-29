package ProcessScheduler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;

public class Scheduler {
	private String schedulerAlgorithm = null;
	private long timeQuantum = 0;
	private boolean quantumExpired = false;
	private Queue<ProcessControlBlock> readyQueue = null;
	private EventLog log = null;

	public Scheduler(Queue<ProcessControlBlock> readyQueue, String schedulerAlgorithm, long timeQuantum, EventLog log) {
		this.log = log;
		this.schedulerAlgorithm = schedulerAlgorithm;
		this.timeQuantum = timeQuantum;
		this.readyQueue = readyQueue;
	}

	public String getAlgorithm() {
		return this.schedulerAlgorithm;
	}

	public long getQuantum() {
		return this.timeQuantum;
	}

	public boolean getQuantumExpired() {
		return this.quantumExpired;
	}

	public Queue<ProcessControlBlock> getReadyQueue() {
		return readyQueue;
	}

	/**
	 * Method to add a pcb to ready queue. 
	 * 
	 * @param PCB
	 */
	public synchronized void addToReadyQueue(ProcessControlBlock PCB) {
		getReadyQueue().add(PCB);
	}

	/**
	 * Method to run algorithm corresponding to what the runtime arguments specify.
	 */
	public int runAlgorithm() {
		if (getAlgorithm().equalsIgnoreCase("FCFS")) {
			FCFS();
			return 1;
		} else if (getAlgorithm().equalsIgnoreCase("RR")) {
			RR();
			return 2;
		} else if (getAlgorithm().equalsIgnoreCase("Priority")) {
			priorityScheduling();
			return 3;
		}
		return -1;
	}
	




	/**
	 * First Come First Served algorithm.
	 */
	public void FCFS() {
	    ProcessControlBlock pcb;

	    synchronized (readyQueue) {
	        pcb = readyQueue.poll();
	    }

	    if (pcb != null) {
	        CPU cpu = new CPU(pcb, log, this);
	        cpu.start();
	        try {
	            cpu.join();
	        } catch (InterruptedException e) {
	            e.printStackTrace();
	        }
	    }
	}
//done

	/**
	 * Round Robin algorithm.
	 */
	public void RR() {
	    ProcessControlBlock pcb;

	    synchronized (readyQueue) {
	        pcb = readyQueue.poll();
	    }

	    if (pcb != null) {
	        CPU cpu = new CPU(pcb, log, this);

	        long quantumToUse = (timeQuantum <= 0) ? pcb.getCPUBurstTime() : timeQuantum;
	        cpu.setTimeQuantum(quantumToUse);

	        cpu.start();
	        try {
	            cpu.join();
	        } catch (InterruptedException e) {
	            e.printStackTrace();
	        }

	        if (pcb.getCPUBurstTime() > 0) {
	            pcb.addContextSwitch();
	            addToReadyQueue(pcb);
	        }
	    }
	}


	/**
	 * Priority scheduling algorithm.
	 * Executes all processes in descending priority order (10 = highest).
	 */
	public void priorityScheduling() {
	    List<ProcessControlBlock> sortedQueue;

	    synchronized (readyQueue) {
	        sortedQueue = new ArrayList<>(readyQueue);
	        sortedQueue.sort(Comparator.comparingInt(ProcessControlBlock::getPriority));

	        readyQueue.clear(); 
	    }

	    for (ProcessControlBlock pcb : sortedQueue) {
	        if (pcb != null) {
	            CPU cpu = new CPU(pcb, log, this);
	            cpu.start();
	            try {
	                cpu.join();
	            } catch (InterruptedException e) {
	                e.printStackTrace();
	            }
	        }
	    }
	}


}
