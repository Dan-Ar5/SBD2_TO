package com.library.common.http;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

public class RequestLoggerMiddleware extends Filter {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("dd/MMM/yyyy HH:mm:ss");

    private static final RequestLoggerMiddleware INSTANCE = new RequestLoggerMiddleware();

    private RequestLoggerMiddleware() {
    }

    public static RequestLoggerMiddleware getInstance() {
        return INSTANCE;
    }

    @Override
    public String description() {
        return "Request Logger";
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            chain.doFilter(exchange);
        } finally {
            int statusCode = exchange.getResponseCode();
            String time = LocalDateTime.now().format(DTF);

            String statusStr = (statusCode != -1) ? String.valueOf(statusCode) : "500";

            String logEntry = String.format("[%s] \"%s %s\" %s", time, method, path, statusStr);

            System.out.println(colorLog(statusCode, logEntry));
        }
    }

    private String colorLog(int status, String msg) {
        String color = "\u001B[32m";

        if (status == -1 || status >= 500) {
            color = "\u001B[31m";
        } else if (status >= 400) {
            color = "\u001B[33m";
        }

        return color + msg + "\u001B[0m";
    }
}