import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.LongAdder;

/**
 * Fires N concurrent "buy 1 ticket" requests at the same ticket type, all released at once.
 * Run (no build needed): java load-tests/OversellTest.java <eventId> <ticketTypeId> [requests]
 */
public class OversellTest {

  public static void main(String[] args) throws Exception {
    if (args.length < 2) {
      System.out.println("Usage: java load-tests/OversellTest.java <eventId> <ticketTypeId> [requests]");
      return;
    }
    String eventId = args[0];
    String ticketTypeId = args[1];
    int requests = args.length > 2 ? Integer.parseInt(args[2]) : 200;

    HttpClient client = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .connectTimeout(Duration.ofSeconds(5))
        .build();
    CountDownLatch startSignal = new CountDownLatch(1);
    Map<Integer, LongAdder> byStatus = new ConcurrentHashMap<>();
    List<Long> latenciesMs = Collections.synchronizedList(new ArrayList<>());

    long startedAt;
    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      for (int i = 0; i < requests; i++) {
        String body = """
            {"buyerEmail":"load%d@example.com","eventId":"%s",\
            "lines":[{"ticketTypeId":"%s","quantity":1}]}"""
            .formatted(i, eventId, ticketTypeId);
        executor.submit(() -> {
          startSignal.await();  // every request waits here, then all go at the same moment
          HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:8080/api/orders"))
              .header("Content-Type", "application/json")
              .POST(HttpRequest.BodyPublishers.ofString(body))
              .build();
          long start = System.nanoTime();
          int status;
          try {
            status = client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
          } catch (Exception e) {
            status = -1;  // connection error
          }
          latenciesMs.add((System.nanoTime() - start) / 1_000_000);
          byStatus.computeIfAbsent(status, s -> new LongAdder()).increment();
          return null;
        });
      }
      startedAt = System.nanoTime();
      startSignal.countDown();
    }  // close() waits for every request to finish
    long elapsedMs = (System.nanoTime() - startedAt) / 1_000_000;

    List<Long> sorted = new ArrayList<>(latenciesMs);
    Collections.sort(sorted);
    System.out.printf("Requests: %d in %d ms (%.0f req/s)%n",
        requests, elapsedMs, requests * 1000.0 / Math.max(elapsedMs, 1));
    new TreeMap<>(byStatus).forEach((status, count) ->
        System.out.printf("  HTTP %s: %d%n", status == -1 ? "error" : status, count.sum()));
    System.out.printf("Latency p50=%d ms, p95=%d ms, max=%d ms%n",
        percentile(sorted, 50), percentile(sorted, 95), sorted.getLast());
  }

  private static long percentile(List<Long> sorted, int p) {
    return sorted.get(Math.min(sorted.size() - 1, (int) Math.ceil(p / 100.0 * sorted.size()) - 1));
  }
}