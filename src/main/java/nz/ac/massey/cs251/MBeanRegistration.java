package nz.ac.massey.cs251;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;

public class MBeanRegistration {
    public static void registerMemAppenderMBean(MemAppender memAppender) throws Exception {
        MBeanServer mBeanServer = ManagementFactory.getPlatformMBeanServer();
        ObjectName objectName = new ObjectName("nz.ac.massey.cs251:type=MemAppender");
        mBeanServer.registerMBean(memAppender, objectName);
        System.out.println("MBeanRegistration registered");
    }
}