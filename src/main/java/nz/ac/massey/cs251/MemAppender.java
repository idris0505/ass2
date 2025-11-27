package nz.ac.massey.cs251;

import org.apache.log4j.AppenderSkeleton;
import org.apache.log4j.Layout;
import org.apache.log4j.spi.LoggingEvent;

import java.util.Collections;
import java.util.List;

import com.google.common.base.Preconditions;


public class MemAppender extends AppenderSkeleton implements MemAppenderMBean{


    private static MemAppender instance;


    private final List<LoggingEvent> events;
    private Layout layout;


    private int maxSize = 100;


    private long discardedLogCount = 0;


    private MemAppender(List<LoggingEvent> events) {
        Preconditions.checkNotNull(events, "Event list must not be null");
        this.events = events;
    }


    public static synchronized MemAppender getInstance(List<LoggingEvent> events) {
        if (instance == null) {
            instance = new MemAppender(events);
        }
        return instance;
    }


    public void setLayout(Layout layout) {
        this.layout = layout;
    }


    public void setMaxSize(int maxSize) {
        Preconditions.checkArgument(maxSize > 0, "maxSize must be positive");
        this.maxSize = maxSize;
    }


    public List<LoggingEvent> getCurrentLogs() {
        return Collections.unmodifiableList(events);
    }


    public List<String> getEventStrings() {
        Preconditions.checkState(layout != null, "Layout must be set to format events");
        return events.stream()
                .map(e -> layout.format(e))
                .toList();
    }




    public long getDiscardedLogCount() {
        return discardedLogCount;
    }

    private final Object lock = new Object();

    @Override
    public void append(LoggingEvent event) {
        synchronized (lock) {
            if (events.size() >= maxSize) {
                events.remove(0);
                discardedLogCount++;
            }
            events.add(event);
        }
    }

    public void printLogs() {
        synchronized (lock) {
            if (layout == null) {
                System.out.println("No layout set, cannot print logs.");
                return;
            }
            for (LoggingEvent event : events) {
                System.out.print(layout.format(event));
            }
            events.clear();
        }
    }

    @Override
    public void close() {

    }

    @Override
    public boolean requiresLayout() {
        return false;
    }

    // MBean 方法实现
    @Override
    public String[] getLogMessages() {
        return events.stream()
                .map(event -> layout.format(event))
                .toArray(String[]::new);
    }

    @Override
    public long getEstimatedSizeOfCachedLogs() {
        return events.stream()
                .mapToInt(event -> layout.format(event).length())
                .sum();
    }

    @Override
    public long getNumberOfLogsDiscarded() {
        return discardedLogCount;
    }
}