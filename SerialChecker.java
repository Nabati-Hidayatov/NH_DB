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
            int open = token.indexOf('(', comma + 1);
            time = Long.parseLong(token.substring(0, comma));
            this.transaction = transaction;
            item = token.substring(open + 1, token.length() - 1);
            write = token.startsWith("WRITE(", comma + 1);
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

        operations.sort(Comparator.comparingLong(operation -> operation.time));
        int[] indegree = new int[graph.size()];
        Map<String, ItemAccesses> items = new HashMap<>();
        for (Operation op : operations) {
            ItemAccesses item = items.computeIfAbsent(op.item, key -> new ItemAccesses());
            int transaction = op.transaction;

            addEdges(item.writers, transaction, graph, indegree);
            if (op.write) {
                addEdges(item.readers, transaction, graph, indegree);
                item.writers.add(transaction);
            } else {
                item.readers.add(transaction);
            }
        }
        System.out.print(isAcyclic(graph, indegree) ? 1 : 0);
    }

    private static void addEdges(Set<Integer> previous, int to,
                                 List<Set<Integer>> graph, int[] indegree) {
        for (int from : previous) {
            if (from != to && graph.get(from).add(to)) {
                indegree[to]++;
            }
        }
    }

    private static boolean isAcyclic(List<Set<Integer>> graph, int[] indegree) {
        Deque<Integer> queue = new ArrayDeque<>();
        for (int transaction = 0; transaction < graph.size(); transaction++) {
            if (indegree[transaction] == 0) {
                queue.add(transaction);
            }
        }

        int processed = 0;
        while (!queue.isEmpty()) {
            int transaction = queue.remove();
            processed++;
            for (int next : graph.get(transaction)) {
                indegree[next]--;
                if (indegree[next] == 0) {
                    queue.add(next);
                }
            }
        }
        return processed == graph.size();
    }
}
