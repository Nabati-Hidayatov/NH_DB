import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;

public class SerialChecker {
    private static class Operation {
        final long time;
        final int transaction;
        final String item;
        final boolean write;

        Operation(String token, int transaction) {
            int comma = token.indexOf(',');
            int openingParen = token.indexOf('(', comma + 1);
            this.time = Long.parseLong(token.substring(0, comma));
            this.transaction = transaction;
            this.item = token.substring(openingParen + 1, token.length() - 1);
            this.write = token.startsWith("WRITE(", comma + 1);
        }
    }

    private static class ItemAccesses {
        final Set<Integer> readers = new HashSet<>();
        final Set<Integer> writers = new HashSet<>();
    }

    public static void main(String[] args) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        List<Operation> operations = new ArrayList<>();
        List<Set<Integer>> graph = new ArrayList<>();

        String line;
        while ((line = input.readLine()) != null) {
            StringTokenizer tokens = new StringTokenizer(line);
            while (tokens.hasMoreTokens()) {
                String token = tokens.nextToken();
                if (token.equals("T")) {
                    graph.add(new HashSet<>());
                } else {
                    operations.add(new Operation(token, graph.size() - 1));
                }
            }
        }

        // Stable sorting keeps input order for operations with the same time.
        operations.sort(Comparator.comparingLong(operation -> operation.time));
        int[] incoming = new int[graph.size()];
        Map<String, ItemAccesses> accessesByItem = new HashMap<>();

        for (Operation operation : operations) {
            ItemAccesses accesses = accessesByItem.computeIfAbsent(
                    operation.item, item -> new ItemAccesses());
            int transaction = operation.transaction;

            addEdges(accesses.writers, transaction, graph, incoming);
            if (operation.write) {
                addEdges(accesses.readers, transaction, graph, incoming);
                accesses.writers.add(transaction);
            } else {
                accesses.readers.add(transaction);
            }
        }

        System.out.print(isAcyclic(graph, incoming) ? 1 : 0);
    }

    private static void addEdges(Set<Integer> earlier, int later,
                                 List<Set<Integer>> graph, int[] incoming) {
        for (int transaction : earlier) {
            if (transaction != later && graph.get(transaction).add(later)) {
                incoming[later]++;
            }
        }
    }

    private static boolean isAcyclic(List<Set<Integer>> graph, int[] incoming) {
        Deque<Integer> ready = new ArrayDeque<>();
        for (int transaction = 0; transaction < graph.size(); transaction++) {
            if (incoming[transaction] == 0) {
                ready.addLast(transaction);
            }
        }

        int processed = 0;
        while (!ready.isEmpty()) {
            int transaction = ready.removeFirst();
            processed++;
            for (int next : graph.get(transaction)) {
                incoming[next]--;
                if (incoming[next] == 0) {
                    ready.addLast(next);
                }
            }
        }
        return processed == graph.size();
    }
}
