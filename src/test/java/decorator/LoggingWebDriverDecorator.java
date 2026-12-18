package decorator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.decorators.Decorated;
import org.openqa.selenium.support.decorators.WebDriverDecorator;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

public final class LoggingWebDriverDecorator
        extends WebDriverDecorator<WebDriver> {

    private static final Logger LOG =
            LogManager.getLogger(LoggingWebDriverDecorator.class);

    private long startTime;

    @Override
    public void beforeCall(Decorated<?> target,
                           Method method,
                           Object[] args) {

        LOG.debug("Executing {}", getMethodDescription(method));
        startTime = System.nanoTime();
    }

    @Override
    public void afterCall(Decorated<?> target,
                          Method method,
                          Object[] args,
                          Object result) {

        long durationMillis = getElapsedTimeMillis();

        LOG.debug("Completed {} in {} ms",
                getMethodDescription(method),
                durationMillis);
    }

    @Override
    public Object onError(Decorated<?> target,
                          Method method,
                          Object[] args,
                          InvocationTargetException exception)
            throws Throwable {
        long durationMillis = getElapsedTimeMillis();

        Throwable cause = exception.getTargetException();
        String exceptionName = cause.getClass().getSimpleName();

        LOG.debug("Failed {} after {} ms: {}",
                getMethodDescription(method),
                durationMillis,
                exceptionName);

        return super.onError(target, method, args, exception);
    }

    private String getMethodDescription(Method method) {
        return method.getDeclaringClass().getSimpleName()
                + "."
                + method.getName()
                + "()";
    }

    private long getElapsedTimeMillis() {
        return TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - startTime
        );
    }
}