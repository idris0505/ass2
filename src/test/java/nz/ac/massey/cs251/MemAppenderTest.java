package nz.ac.massey.cs251;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MemAppenderTest {

    private List<LoggingEvent> list;
    private MemAppender appender;

    @BeforeEach
    void setUp() {
        list = new ArrayList<>();
        appender = MemAppender.getInstance(list);
        appender.setMaxSize(3);
    }

    @Test
    void singletonSameInstance() {

        assertSame(appender, MemAppender.getInstance(list));
    }

    @Test
    void appendAndDiscard() {
        Logger logger = Logger.getLogger("test");
        logger.setAdditivity(false);
        logger.removeAllAppenders();
        logger.addAppender(appender);
        logger.setLevel(Level.INFO);

        for (int i = 0; i < 5; i++) {
            logger.info("msg" + i);
        }

        assertEquals(3, appender.getCurrentLogs().size());
        assertEquals(2, appender.getDiscardedLogCount());
    }

    @Test
    void getCurrentLogsUnmodifiable() {
        Logger logger = Logger.getLogger("test");
        appender.append(new LoggingEvent("test", logger, Level.INFO, "msg", null));
        assertThrows(UnsupportedOperationException.class,
                () -> appender.getCurrentLogs().clear());
    }

    @Test
    void printLogsClearsMemory() {
        Logger logger = Logger.getLogger("test");
        appender.setLayout(new org.apache.log4j.SimpleLayout());
        appender.append(new LoggingEvent("test", logger, Level.INFO, "msg", null));
        appender.printLogs();
        assertTrue(list.isEmpty());
    }
}