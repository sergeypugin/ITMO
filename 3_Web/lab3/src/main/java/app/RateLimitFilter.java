package app;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public final class RateLimitFilter implements Filter {

    private static final int MAX_REQUESTS = 1;
    private static final long NANOS_PER_SECOND = 1_000_000_000L; // 1 секунда
    private static final long WINDOW_NS = 30 * NANOS_PER_SECOND; // 30 секунд
    private static final int MAX_TRACKED_IPS = 10_000;
    // В HttpServletResponse константы для 429 нет: код введён в RFC 6585 (2012),
    // сейчас описан в RFC 9110 "HTTP Semantics" (2022), на который опирается Jakarta Servlet
    private static final int TOO_MANY_REQUESTS = 429;
    private static final String WINDOWS_ATTRIBUTE = "rateLimitWindows";
    private static final String UNKNOWN_IP = "unknown";

    // Сериализует допуск новых IP: eviction и проверка cap атомарны относительно друг друга
    private final Object admissionLock = new Object();
    private ServletContext context;
    private ConcurrentMap<String, Deque<Long>> windowsByIp;

    @Override
    public void init(FilterConfig config) {
        context = config.getServletContext();
        windowsByIp = new ConcurrentHashMap<>();
        context.setAttribute(WINDOWS_ATTRIBUTE, windowsByIp);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest http) || !(response instanceof HttpServletResponse httpResponse)) {
            throw new ServletException("RateLimitFilter supports HTTP requests only");
        }

        if (!isLimitable(http)) {
            chain.doFilter(request, response);
            return;
        }

        String addr = http.getRemoteAddr();
        String key = addr != null ? addr : UNKNOWN_IP;

        long retryAfterSeconds = tryReserve(key);
        if (retryAfterSeconds > 0) {
            deny(key, httpResponse, retryAfterSeconds);
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean isLimitable(HttpServletRequest request) {
        return "POST".equals(request.getMethod());
    }

    private long tryReserve(String key) {
        long[] decision = new long[1];
        if (windowsByIp.computeIfPresent(key, (k, stamps) -> {
            reserve(stamps, decision);
            return stamps;
        }) != null) {
            return decision[0];
        }

        synchronized (admissionLock) {
            if (windowsByIp.computeIfPresent(key, (k, stamps) -> {
                reserve(stamps, decision);
                return stamps;
            }) != null) {
                return decision[0];
            }

            if (windowsByIp.size() >= MAX_TRACKED_IPS) {
                evictStale();
            }
            if (windowsByIp.size() >= MAX_TRACKED_IPS) {
                return 0;
            }
            Deque<Long> created = new ArrayDeque<>();
            // Резерв добавлен до публикации: evict не может увидеть пустого окна,
            // а поток-создатель работает с deque до того, как её увидят другие
            created.addLast(System.nanoTime());
            windowsByIp.put(key, created);
            return 0;
        }
    }

    private void reserve(Deque<Long> stamps, long[] decision) {
        synchronized (stamps) {
            long now = System.nanoTime();
            while (!stamps.isEmpty() && stamps.peekFirst() <= now - WINDOW_NS) {
                stamps.pollFirst();
            }
            if (stamps.size() >= MAX_REQUESTS) {
                decision[0] = (stamps.peekFirst() - (now - WINDOW_NS) + NANOS_PER_SECOND - 1) / NANOS_PER_SECOND;
            } else {
                stamps.addLast(now);
            }
        }
    }

    private void evictStale() {
        long oldestAllowed = System.nanoTime() - WINDOW_NS;
        windowsByIp.forEach((key, window) -> windowsByIp.computeIfPresent(key, (k, stamps) -> {
            synchronized (stamps) {
                Long newest = stamps.peekLast();
                return newest != null && newest <= oldestAllowed ? null : stamps;
            }
        }));
    }

    private void deny(String key, HttpServletResponse response, long retryAfterSeconds) throws IOException {
        context.log("RateLimitFilter: 429 for " + key + ", retry after " + retryAfterSeconds + " s");
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
        response.sendError(TOO_MANY_REQUESTS);
    }
}
