import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;

/**
 * Professional Task Scheduler
 * A robust task scheduling system with cron-like functionality
 * 
 * @author x0VIER
 * @version 1.0
 */
public class TaskScheduler {
    
    private final ScheduledExecutorService executor;
    private final Map<String, ScheduledFuture<?>> scheduledTasks;
    private final Map<String, Task> tasks;
    
    public TaskScheduler() {
        this(Runtime.getRuntime().availableProcessors());
    }
    
    public TaskScheduler(int threadPoolSize) {
        this.executor = Executors.newScheduledThreadPool(threadPoolSize);
        this.scheduledTasks = new ConcurrentHashMap<>();
        this.tasks = new ConcurrentHashMap<>();
    }
    
    /**
     * Task interface for scheduled execution
     */
    public interface Task {
        void execute();
        String getName();
        String getDescription();
    }
    
    /**
     * Schedule a task to run once after a delay
     */
    public void scheduleOnce(String taskId, Task task, long delay, TimeUnit unit) {
        System.out.println("📅 Scheduling task: " + taskId);
        System.out.println("   Delay: " + delay + " " + unit);
        
        ScheduledFuture<?> future = executor.schedule(() -> {
            executeTask(taskId, task);
        }, delay, unit);
        
        scheduledTasks.put(taskId, future);
        tasks.put(taskId, task);
    }
    
    /**
     * Schedule a task to run repeatedly at fixed rate
     */
    public void scheduleAtFixedRate(String taskId, Task task, long initialDelay, 
                                   long period, TimeUnit unit) {
        System.out.println("🔄 Scheduling recurring task: " + taskId);
        System.out.println("   Initial delay: " + initialDelay + " " + unit);
        System.out.println("   Period: " + period + " " + unit);
        
        ScheduledFuture<?> future = executor.scheduleAtFixedRate(() -> {
            executeTask(taskId, task);
        }, initialDelay, period, unit);
        
        scheduledTasks.put(taskId, future);
        tasks.put(taskId, task);
    }
    
    /**
     * Schedule a task to run repeatedly with fixed delay between executions
     */
    public void scheduleWithFixedDelay(String taskId, Task task, long initialDelay,
                                      long delay, TimeUnit unit) {
        System.out.println("⏱️  Scheduling task with fixed delay: " + taskId);
        System.out.println("   Initial delay: " + initialDelay + " " + unit);
        System.out.println("   Delay between executions: " + delay + " " + unit);
        
        ScheduledFuture<?> future = executor.scheduleWithFixedDelay(() -> {
            executeTask(taskId, task);
        }, initialDelay, delay, unit);
        
        scheduledTasks.put(taskId, future);
        tasks.put(taskId, task);
    }
    
    /**
     * Schedule a task to run at specific time
     */
    public void scheduleAt(String taskId, Task task, LocalDateTime dateTime) {
        long delay = Duration.between(LocalDateTime.now(), dateTime).toMillis();
        
        if (delay < 0) {
            System.err.println("❌ Cannot schedule task in the past: " + taskId);
            return;
        }
        
        System.out.println("🕐 Scheduling task at: " + 
            dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        scheduleOnce(taskId, task, delay, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Schedule a daily task at specific time
     */
    public void scheduleDaily(String taskId, Task task, LocalTime time) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextRun = LocalDateTime.of(LocalDate.now(), time);
        
        if (nextRun.isBefore(now)) {
            nextRun = nextRun.plusDays(1);
        }
        
        long initialDelay = Duration.between(now, nextRun).toMillis();
        long period = TimeUnit.DAYS.toMillis(1);
        
        System.out.println("📆 Scheduling daily task: " + taskId);
        System.out.println("   Time: " + time);
        System.out.println("   Next run: " + nextRun.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        scheduleAtFixedRate(taskId, task, initialDelay, period, TimeUnit.MILLISECONDS);
    }
    
    /**
     * Execute a task with error handling and logging
     */
    private void executeTask(String taskId, Task task) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        
        try {
            System.out.println("\n▶️  Executing task: " + taskId);
            System.out.println("   Time: " + timestamp);
            System.out.println("   Description: " + task.getDescription());
            
            long startTime = System.currentTimeMillis();
            task.execute();
            long duration = System.currentTimeMillis() - startTime;
            
            System.out.println("✅ Task completed: " + taskId);
            System.out.println("   Duration: " + duration + "ms\n");
            
        } catch (Exception e) {
            System.err.println("❌ Task failed: " + taskId);
            System.err.println("   Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Cancel a scheduled task
     */
    public boolean cancelTask(String taskId) {
        ScheduledFuture<?> future = scheduledTasks.get(taskId);
        
        if (future != null) {
            boolean cancelled = future.cancel(false);
            if (cancelled) {
                scheduledTasks.remove(taskId);
                tasks.remove(taskId);
                System.out.println("🛑 Cancelled task: " + taskId);
                return true;
            }
        }
        
        System.err.println("⚠️  Task not found or already completed: " + taskId);
        return false;
    }
    
    /**
     * Get status of a task
     */
    public String getTaskStatus(String taskId) {
        ScheduledFuture<?> future = scheduledTasks.get(taskId);
        
        if (future == null) {
            return "NOT_SCHEDULED";
        } else if (future.isDone()) {
            return "COMPLETED";
        } else if (future.isCancelled()) {
            return "CANCELLED";
        } else {
            long delay = future.getDelay(TimeUnit.SECONDS);
            return "SCHEDULED (next run in " + delay + "s)";
        }
    }
    
    /**
     * List all scheduled tasks
     */
    public void listTasks() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("SCHEDULED TASKS");
        System.out.println("=".repeat(70));
        
        if (tasks.isEmpty()) {
            System.out.println("No tasks scheduled");
        } else {
            for (Map.Entry<String, Task> entry : tasks.entrySet()) {
                String taskId = entry.getKey();
                Task task = entry.getValue();
                String status = getTaskStatus(taskId);
                
                System.out.println("\nTask ID: " + taskId);
                System.out.println("  Name: " + task.getName());
                System.out.println("  Description: " + task.getDescription());
                System.out.println("  Status: " + status);
            }
        }
        
        System.out.println("=".repeat(70) + "\n");
    }
    
    /**
     * Shutdown the scheduler
     */
    public void shutdown() {
        System.out.println("🔌 Shutting down task scheduler...");
        executor.shutdown();
        
        try {
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        System.out.println("✅ Task scheduler shut down");
    }
    
    /**
     * Main method with example usage
     */
    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("PROFESSIONAL TASK SCHEDULER v1.0");
        System.out.println("=".repeat(70) + "\n");
        
        TaskScheduler scheduler = new TaskScheduler();
        
        // Example 1: One-time task
        scheduler.scheduleOnce("backup", new Task() {
            @Override
            public void execute() {
                System.out.println("  → Running backup...");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("  → Backup completed!");
            }
            
            @Override
            public String getName() {
                return "Database Backup";
            }
            
            @Override
            public String getDescription() {
                return "Backup database to remote storage";
            }
        }, 2, TimeUnit.SECONDS);
        
        // Example 2: Recurring task
        scheduler.scheduleAtFixedRate("health-check", new Task() {
            private int count = 0;
            
            @Override
            public void execute() {
                count++;
                System.out.println("  → Health check #" + count);
                System.out.println("  → All systems operational");
            }
            
            @Override
            public String getName() {
                return "System Health Check";
            }
            
            @Override
            public String getDescription() {
                return "Check system health and report status";
            }
        }, 1, 3, TimeUnit.SECONDS);
        
        // Example 3: Daily task
        scheduler.scheduleDaily("report", new Task() {
            @Override
            public void execute() {
                System.out.println("  → Generating daily report...");
                System.out.println("  → Report generated successfully");
            }
            
            @Override
            public String getName() {
                return "Daily Report";
            }
            
            @Override
            public String getDescription() {
                return "Generate and send daily analytics report";
            }
        }, LocalTime.of(9, 0));
        
        // List all tasks
        scheduler.listTasks();
        
        // Keep running for demo
        try {
            Thread.sleep(15000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Cancel a task
        scheduler.cancelTask("health-check");
        
        // List tasks again
        scheduler.listTasks();
        
        // Shutdown
        scheduler.shutdown();
    }
}
