package nz.ac.massey.cs251;

import org.apache.log4j.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.LinkedList;

public class StressTest {

    private static final int LOG_COUNT = 10_000;

    @ParameterizedTest
    @ValueSource(ints = {1000000})

    void stress(int maxSize) throws Exception {
        Logger root = Logger.getRootLogger();
        root.removeAllAppenders();

        MemAppender memArr = MemAppender.getInstance(new ArrayList<>());
        memArr.setMaxSize(maxSize);
        memArr.setLayout(new PatternLayout("%p - %m%n"));
        root.addAppender(memArr);
        long t1 = runLogs();
        long mem1 = measureMemory();

        root.removeAllAppenders();
        MemAppender memLnk = MemAppender.getInstance(new LinkedList<>());
        memLnk.setMaxSize(maxSize);
        memLnk.setLayout(new PatternLayout("%p - %m%n"));
        root.addAppender(memLnk);
        long t2 = runLogs();
        long mem2 = measureMemory();

        root.removeAllAppenders();
        ConsoleAppender con = new ConsoleAppender(new PatternLayout("%p - %m%n"));
        root.addAppender(con);
        long t3 = runLogs();
        long mem3 = measureMemory();

        root.removeAllAppenders();
        FileAppender file = new FileAppender(new PatternLayout("%p - %m%n"), "stress.log", false);
        root.addAppender(file);
        long t4 = runLogs();
        long mem4 = measureMemory();

        root.removeAllAppenders();
        memArr = MemAppender.getInstance(new ArrayList<>());
        memArr.setMaxSize(maxSize);
        memArr.setLayout(new VelocityLayout("[$p] $m$n"));
        root.addAppender(memArr);
        long t5 = runLogs();
        long mem5 = measureMemory();

        System.out.printf("%d,%d,%d,%d,%d,%d,%d,%d,%d,%d,%d%n",
                maxSize, t1, t2, t3, t4, t5, mem1, mem2, mem3, mem4, mem5);
    }

    private long runLogs() {
        Logger log = Logger.getLogger(StressTest.class);
        Runtime.getRuntime().gc();
        long t0 = System.nanoTime();
        for (int i = 0; i < LOG_COUNT; i++) {
//            log.info("msg " + i);
        }
        return (System.nanoTime() - t0) / 1_000_000;
    }

    private long measureMemory() {
        Runtime rt = Runtime.getRuntime();
        rt.gc();
        try { Thread.sleep(200); } catch (InterruptedException ignore) {}
        return (rt.totalMemory() - rt.freeMemory()) / 1024;
    }
}