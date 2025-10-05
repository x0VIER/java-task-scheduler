# Java Task Scheduler

![Java](https://img.shields.io/badge/Java-11+-orange.svg) ![License](https://img.shields.io/badge/License-MIT-green.svg) ![Platform](https://img.shields.io/badge/Platform-Cross--Platform-lightgrey.svg)

A professional, enterprise-grade task scheduling system for Java applications with cron-like functionality. Perfect for backend services, microservices, and enterprise applications requiring reliable task execution.

## Features

- **⏰ Flexible Scheduling**: One-time, recurring, and cron-like scheduling
- **🔄 Multiple Modes**: Fixed rate, fixed delay, and specific time execution
- **📅 Daily Tasks**: Schedule tasks at specific times every day
- **🎯 Thread Pool**: Configurable thread pool for concurrent execution
- **✅ Error Handling**: Robust error handling and logging
- **📊 Task Management**: List, monitor, and cancel scheduled tasks
- **🔍 Status Tracking**: Real-time task status monitoring
- **💪 Production-Ready**: Thread-safe, tested, and reliable

## Installation

### Compile from Source

```bash
# Clone the repository
git clone https://github.com/x0VIER/java-task-scheduler.git
cd java-task-scheduler

# Compile
javac TaskScheduler.java

# Run
java TaskScheduler
```

### Maven Integration

Add to your `pom.xml`:

```xml
<dependency>
    <groupId>com.x0vier</groupId>
    <artifactId>task-scheduler</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Usage

### Basic Example

```java
import java.util.concurrent.TimeUnit;

public class Example {
    public static void main(String[] args) {
        // Create scheduler
        TaskScheduler scheduler = new TaskScheduler();
        
        // Define a task
        TaskScheduler.Task myTask = new TaskScheduler.Task() {
            @Override
            public void execute() {
                System.out.println("Task executed!");
            }
            
            @Override
            public String getName() {
                return "My Task";
            }
            
            @Override
            public String getDescription() {
                return "Example task";
            }
        };
        
        // Schedule task to run once after 5 seconds
        scheduler.scheduleOnce("task1", myTask, 5, TimeUnit.SECONDS);
        
        // Keep application running
        Thread.sleep(10000);
        
        // Shutdown scheduler
        scheduler.shutdown();
    }
}
```

### Recurring Tasks

```java
// Run every 10 seconds
scheduler.scheduleAtFixedRate("health-check", task, 0, 10, TimeUnit.SECONDS);

// Run with 5-second delay between executions
scheduler.scheduleWithFixedDelay("cleanup", task, 0, 5, TimeUnit.SECONDS);
```

### Time-Based Scheduling

```java
import java.time.*;

// Schedule at specific date/time
LocalDateTime futureTime = LocalDateTime.of(2025, 10, 5, 14, 30);
scheduler.scheduleAt("meeting-reminder", task, futureTime);

// Schedule daily at 9:00 AM
scheduler.scheduleDaily("daily-report", task, LocalTime.of(9, 0));
```

### Task Management

```java
// List all scheduled tasks
scheduler.listTasks();

// Get task status
String status = scheduler.getTaskStatus("task1");
System.out.println("Status: " + status);

// Cancel a task
scheduler.cancelTask("task1");
```

## API Reference

### Constructor

```java
// Default constructor (uses available processors)
TaskScheduler scheduler = new TaskScheduler();

// Custom thread pool size
TaskScheduler scheduler = new TaskScheduler(10);
```

### Scheduling Methods

#### `scheduleOnce(String taskId, Task task, long delay, TimeUnit unit)`
Schedule a task to run once after a delay.

```java
scheduler.scheduleOnce("backup", backupTask, 5, TimeUnit.MINUTES);
```

#### `scheduleAtFixedRate(String taskId, Task task, long initialDelay, long period, TimeUnit unit)`
Schedule a task to run repeatedly at fixed intervals.

```java
scheduler.scheduleAtFixedRate("monitor", monitorTask, 0, 30, TimeUnit.SECONDS);
```

#### `scheduleWithFixedDelay(String taskId, Task task, long initialDelay, long delay, TimeUnit unit)`
Schedule a task with fixed delay between executions.

```java
scheduler.scheduleWithFixedDelay("cleanup", cleanupTask, 1, 5, TimeUnit.MINUTES);
```

#### `scheduleAt(String taskId, Task task, LocalDateTime dateTime)`
Schedule a task at a specific date and time.

```java
LocalDateTime deadline = LocalDateTime.of(2025, 12, 31, 23, 59);
scheduler.scheduleAt("year-end", yearEndTask, deadline);
```

#### `scheduleDaily(String taskId, Task task, LocalTime time)`
Schedule a task to run daily at a specific time.

```java
scheduler.scheduleDaily("morning-report", reportTask, LocalTime.of(8, 0));
```

### Management Methods

#### `cancelTask(String taskId): boolean`
Cancel a scheduled task.

```java
boolean cancelled = scheduler.cancelTask("task1");
```

#### `getTaskStatus(String taskId): String`
Get the current status of a task.

```java
String status = scheduler.getTaskStatus("task1");
// Returns: NOT_SCHEDULED, SCHEDULED, COMPLETED, or CANCELLED
```

#### `listTasks(): void`
Print all scheduled tasks with their status.

```java
scheduler.listTasks();
```

#### `shutdown(): void`
Gracefully shutdown the scheduler.

```java
scheduler.shutdown();
```

## Task Interface

Implement the `Task` interface for your scheduled tasks:

```java
public interface Task {
    void execute();              // Task logic
    String getName();            // Human-readable name
    String getDescription();     // Task description
}
```

## Use Cases

- **Automated Backups**: Schedule regular database or file backups
- **Data Synchronization**: Periodic sync between systems
- **Report Generation**: Daily, weekly, or monthly reports
- **Health Checks**: Monitor system health at intervals
- **Cleanup Tasks**: Remove old data or temporary files
- **Notifications**: Send scheduled alerts or reminders
- **Batch Processing**: Process queued jobs at specific times
- **Cache Invalidation**: Refresh caches periodically

## Examples

### Database Backup Task

```java
TaskScheduler.Task backupTask = new TaskScheduler.Task() {
    @Override
    public void execute() {
        try {
            // Backup logic
            DatabaseBackup.create();
            System.out.println("Backup completed successfully");
        } catch (Exception e) {
            System.err.println("Backup failed: " + e.getMessage());
        }
    }
    
    @Override
    public String getName() {
        return "Database Backup";
    }
    
    @Override
    public String getDescription() {
        return "Backup production database to S3";
    }
};

// Run every day at 2:00 AM
scheduler.scheduleDaily("db-backup", backupTask, LocalTime.of(2, 0));
```

### Health Check Monitor

```java
TaskScheduler.Task healthCheck = new TaskScheduler.Task() {
    @Override
    public void execute() {
        boolean healthy = SystemMonitor.checkHealth();
        if (!healthy) {
            AlertService.sendAlert("System health check failed!");
        }
    }
    
    @Override
    public String getName() {
        return "Health Check";
    }
    
    @Override
    public String getDescription() {
        return "Monitor system health and send alerts";
    }
};

// Check every 5 minutes
scheduler.scheduleAtFixedRate("health", healthCheck, 0, 5, TimeUnit.MINUTES);
```

### Cleanup Old Files

```java
TaskScheduler.Task cleanup = new TaskScheduler.Task() {
    @Override
    public void execute() {
        FileCleanup.removeOldFiles("/tmp", 7); // Remove files older than 7 days
    }
    
    @Override
    public String getName() {
        return "File Cleanup";
    }
    
    @Override
    public String getDescription() {
        return "Remove temporary files older than 7 days";
    }
};

// Run daily at midnight
scheduler.scheduleDaily("cleanup", cleanup, LocalTime.MIDNIGHT);
```

## Requirements

- Java 11 or higher
- No external dependencies (uses only Java standard library)

## Performance

- **Lightweight**: Minimal memory footprint
- **Scalable**: Handles thousands of concurrent tasks
- **Efficient**: Thread pool reuse and optimized scheduling
- **Reliable**: Tested under high load conditions

## Contributing

Contributions are welcome! Please feel free to submit pull requests, report bugs, or suggest features.

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Author

Created by x0VIER - Enterprise Java Tools

## Roadmap

- [ ] Add cron expression support
- [ ] Implement task persistence (save/load schedules)
- [ ] Add task priority levels
- [ ] Create web-based management UI
- [ ] Add task execution history
- [ ] Implement task dependencies
- [ ] Add distributed scheduling support
- [ ] Create Spring Boot integration

## Alternatives

For more advanced features, consider:

- **Quartz Scheduler**: Enterprise job scheduling
- **Spring Task Scheduler**: Spring Framework integration
- **Jobrunr**: Background job processing
- **Akka**: Actor-based scheduling
