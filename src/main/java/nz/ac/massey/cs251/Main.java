package nz.ac.massey.cs251;

import nz.ac.massey.cs251.MemAppender;
import nz.ac.massey.cs251.MBeanRegistration;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        MemAppender memAppender = MemAppender.getInstance(new ArrayList<>());
        MBeanRegistration.registerMemAppenderMBean(memAppender);
        new Scanner(System.in).nextLine();
    }
}