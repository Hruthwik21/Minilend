package com.minilend.api;

import com.minilend.model.*;
import com.minilend.observer.ConsoleNotificationListener;
import com.minilend.observer.LoanEventPublisher;
import com.minilend.repository.impl.InMemoryCreditLineRepository;
import com.minilend.repository.impl.InMemoryLoanRepository;
import com.minilend.repository.impl.InMemoryRepaymentRepository;
import com.minilend.repository.impl.InMemoryTransactionRepository;
import com.minilend.service.CreditLineService;
import com.minilend.service.EligibilityService;
import com.minilend.service.LoanMarketplaceService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Minimal REST layer over the marketplace, built on the JDK's built-in
 * HttpServer so the demo runs with zero extra runtime dependencies.
 *
 * Endpoints:
 *   POST /applications         -> apply for a loan, returns ranked offers
 *   POST /applications/{id}/accept?offerId=...  -> accept an offer, returns repayment schedule
 *   GET  /applications/{id}    -> view an application and its offers
 *
 * This is intentionally a thin adapter: all business logic lives in
 * LoanMarketplaceService. In production this would be a Spring Boot
 * controller with Jackson-based (de)serialization (see pom.xml); JSON here
 * is hand-built to avoid pulling in a framework for a demo server.
 */
public class ApiServer {

    private final LoanMarketplaceService marketplace;
    private final CreditLineService creditLineService;
    private final Map<String, LoanApplication> applicationsById = new ConcurrentHashMap<>();

    public ApiServer(LoanMarketplaceService marketplace, CreditLineService creditLineService) {
        this.marketplace = marketplace;
        this.creditLineService = creditLineService;
    }

    public static void main(String[] args) throws IOException {
        LoanEventPublisher eventPublisher = new LoanEventPublisher();
        eventPublisher.subscribe(new ConsoleNotificationListener());

        LoanServiceProvider lsp = new LoanServiceProvider("MiniLend LSP", new BigDecimal("2.0"));
        lsp.onboardLender(new BankLender("HDFC Bank", "BANK-LIC-001", new BigDecimal("10.5")));
        lsp.onboardLender(new NbfcLender("Bajaj Finserv", "NBFC-LIC-002", new BigDecimal("14.0")));

        LoanMarketplaceService marketplace = new LoanMarketplaceService(
                lsp, new EligibilityService(),
                new InMemoryLoanRepository(), new InMemoryRepaymentRepository(),
                new InMemoryTransactionRepository(), eventPublisher);

        CreditLineService creditLineService = new CreditLineService(
                new InMemoryCreditLineRepository(), new InMemoryTransactionRepository());

        new ApiServer(marketplace, creditLineService).start(8080);
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/applications", this::handleApplications);
        server.createContext("/health", exchange -> respond(exchange, 200, "{\"status\":\"UP\"}"));
        server.setExecutor(null);
        server.start();
        System.out.println("MiniLend API listening on http://localhost:" + port);
    }

    private void handleApplications(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if ("POST".equals(method) && path.equals("/applications")) {
                handleApply(exchange);
            } else if ("GET".equals(method) && path.matches("/applications/[^/]+")) {
                handleGetApplication(exchange, extractId(path));
            } else if ("POST".equals(method) && path.matches("/applications/[^/]+/accept")) {
                handleAccept(exchange, extractId(path));
            } else {
                respond(exchange, 404, "{\"error\":\"not found\"}");
            }
        } catch (Exception e) {
            respond(exchange, 500, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
        }
    }

    /**
     * Demo apply endpoint — accepts a fixed sample borrower for simplicity
     * (a real controller would parse a JSON body via Jackson per pom.xml).
     */
    private void handleApply(HttpExchange exchange) throws IOException {
        Borrower borrower = new Borrower("Demo Borrower", "9000000000", "demo@example.com",
                "ABCDE1234F", 710, new BigDecimal("50000"), true);

        LoanApplication application = marketplace.apply(borrower, new BigDecimal("100000"), 12, "API demo");
        applicationsById.put(application.getId(), application);

        List<LoanOffer> offers = marketplace.rankedOffers(application);
        String json = "{\"applicationId\":\"" + application.getId() + "\",\"status\":\"" + application.getStatus()
                + "\",\"offers\":[" + offers.stream().map(this::offerJson).collect(Collectors.joining(",")) + "]}";
        respond(exchange, 201, json);
    }

    private void handleGetApplication(HttpExchange exchange, String id) throws IOException {
        LoanApplication application = applicationsById.get(id);
        if (application == null) {
            respond(exchange, 404, "{\"error\":\"application not found\"}");
            return;
        }
        String json = "{\"applicationId\":\"" + application.getId() + "\",\"status\":\"" + application.getStatus()
                + "\",\"offers\":[" + application.getOffers().stream().map(this::offerJson).collect(Collectors.joining(",")) + "]}";
        respond(exchange, 200, json);
    }

    private void handleAccept(HttpExchange exchange, String id) throws IOException {
        LoanApplication application = applicationsById.get(id);
        if (application == null) {
            respond(exchange, 404, "{\"error\":\"application not found\"}");
            return;
        }
        String query = exchange.getRequestURI().getQuery();
        String offerId = parseQueryParam(query, "offerId");
        LoanOffer selected = application.getOffers().stream()
                .filter(o -> o.getId().equals(offerId))
                .findFirst()
                .orElse(null);
        if (selected == null) {
            respond(exchange, 400, "{\"error\":\"offerId not found on this application\"}");
            return;
        }

        List<Repayment> schedule = marketplace.acceptOffer(application, selected);
        String json = "{\"applicationId\":\"" + application.getId() + "\",\"status\":\"" + application.getStatus()
                + "\",\"installments\":" + schedule.size() + ",\"emi\":" + selected.getEmiAmount() + "}";
        respond(exchange, 200, json);
    }

    private String offerJson(LoanOffer offer) {
        return String.format(
                "{\"offerId\":\"%s\",\"lender\":\"%s\",\"amount\":%s,\"rate\":%s,\"type\":\"%s\",\"emi\":%s}",
                offer.getId(), escape(offer.getLender().getName()), offer.getApprovedAmount(),
                offer.getInterestRate(), offer.getInterestType(), offer.getEmiAmount());
    }

    private String extractId(String path) {
        String[] parts = path.split("/");
        return parts[2];
    }

    private String parseQueryParam(String query, String key) {
        if (query == null) return null;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key)) {
                return kv[1];
            }
        }
        return null;
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("\"", "\\\"");
    }

    private void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
