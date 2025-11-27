package nz.ac.massey.cs251;

import org.apache.log4j.Layout;
import org.apache.log4j.spi.LoggingEvent;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;

import java.io.StringWriter;
import java.util.Date;

public class VelocityLayout extends Layout {

    private final VelocityEngine engine;
    private String pattern = "[$p] $c $d: $m$n";

    public VelocityLayout() {
        engine = new VelocityEngine();
        engine.setProperty(RuntimeConstants.RESOURCE_LOADER, "classpath");
        engine.init();
    }

    public VelocityLayout(String pattern) {
        this();
        this.pattern = pattern;
    }

    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    @Override
    public String format(LoggingEvent event) {
        VelocityContext ctx = new VelocityContext();
        ctx.put("c", event.getLoggerName());
        ctx.put("d", new Date(event.getTimeStamp()).toString());
        ctx.put("m", event.getRenderedMessage());
        ctx.put("p", event.getLevel().toString());
        ctx.put("t", event.getThreadName());
        ctx.put("n", System.lineSeparator());

        StringWriter sw = new StringWriter();
        engine.evaluate(ctx, sw, "log", pattern);
        return sw.toString();
    }

    @Override
    public boolean ignoresThrowable() {
        return true;
    }

    @Override
    public void activateOptions() {}
}