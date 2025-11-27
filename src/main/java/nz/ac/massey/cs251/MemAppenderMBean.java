package nz.ac.massey.cs251;

import javax.management.DynamicMBean;
import javax.management.MBeanInfo;
import javax.management.MBeanAttributeInfo;
import javax.management.MBeanConstructorInfo;
import javax.management.MBeanNotificationInfo;
import javax.management.MBeanOperationInfo;
import javax.management.MBeanParameterInfo;

public interface MemAppenderMBean{

    String[] getLogMessages();

    long getEstimatedSizeOfCachedLogs();


    long getNumberOfLogsDiscarded();
}