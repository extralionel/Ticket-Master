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
 * Fires N concurrent GET requests at one URL, all released at once.
 * Run (no build needed): java load-tests/GetLoadTest.java <url> [requests]
 */
public class GetLoadTest {

  public static void main(String[] args) throws Exception {
    if (args.length < 1) {
      System.out.println("Usage: java load-tests/GetLoadTest.java <url> [requests]");
      return;
    }
    URI uri = URI.create(args[0]);
    int requests = args.length > 1 ? Integer.parseInt(args[1]) : 1000;

    HttpClient client = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .connectTimeout(Duration.ofSeconds(10))
        .build();
    CountDownLatch startSignal = new CountDownLatch(1);
    Map<Integer, LongAdder> byStatus = new ConcurrentHashMap<>();
    List<Long> latenciesMs = Collections.synchronizedList(new ArrayList<>());

    long startedAt;
    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      for (int i = 0; i < requests; i++) {
        executor.submit(() -> {
          startSignal.await();
          HttpRequest request = HttpRequest.newBuilder(uri)
              .timeout(Duration.ofSeconds(60))
              .GET()
              .build();
          long start = System.nanoTime();
          int status;
          try {
            status = client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
          } catch (Exception e) {
            status = -1;
          }
          latenciesMs.add((System.nanoTime() - start) / 1_000_000);
          byStatus.computeIfAbsent(status, s -> new LongAdder()).increment();
          return null;
        });
      }
      startedAt = System.nanoTime();
      startSignal.countDown();
    }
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