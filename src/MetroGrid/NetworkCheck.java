package MetroGrid;
import java.util.*;

public class NetworkCheck {

    public static void bfs(CityMap map, int start) {
        boolean[] visited = new boolean[map.numLocations];
        Queue<Integer> q = new LinkedList<>();
        visited[start] = true;
        q.add(start);

        System.out.print("BFS Order: ");
        while (!q.isEmpty()) {
            int u = q.poll();
            System.out.print(map.names[u] + " -> ");
            for (CityMap.Edge e : map.adjList.get(u)) {
                if (!visited[e.to]) {
                    visited[e.to] = true;
                    q.add(e.to);
                }
            }
        }
        System.out.println("END");
    }

    public static void dfs(CityMap map, int start) {
        boolean[] visited = new boolean[map.numLocations];
        System.out.print("DFS Order: ");
        dfsHelper(map, start, visited);
        System.out.println("END");
    }

    private static void dfsHelper(CityMap map, int u, boolean[] visited) {
        visited[u] = true;
        System.out.print(map.names[u] + " -> ");
        for (CityMap.Edge e : map.adjList.get(u)) {
            if (!visited[e.to]) {
                dfsHelper(map, e.to, visited);
            }
        }
    }

    public static void checkConnectivity(CityMap map) {
        boolean[] visited = new boolean[map.numLocations];
        int componentCount = 0;

        for (int i = 0; i < map.numLocations; i++) {
            if (!visited[i]) {
                componentCount++;
                List<String> area = new ArrayList<>();
                Queue<Integer> q = new LinkedList<>();
                visited[i] = true;
                q.add(i);
                while (!q.isEmpty()) {
                    int u = q.poll();
                    area.add(map.names[u]);
                    for (CityMap.Edge e : map.adjList.get(u)) {
                        if (!visited[e.to]) {
                            visited[e.to] = true;
                            q.add(e.to);
                        }
                    }
                }
                if (componentCount > 1 || area.size() < map.numLocations) {
                    System.out.println("Area " + componentCount + ": " + area);
                }
            }
        }

        if (componentCount == 1) {
            System.out.println("The whole city IS fully connected.");
        } else {
            System.out.println("The city is NOT fully connected (" + componentCount + " separate areas).");
        }
    }

    public static void fewestRoads(CityMap map, int start, int end) {
        boolean[] visited = new boolean[map.numLocations];
        int[] parent = new int[map.numLocations];
        Arrays.fill(parent, -1);
        Queue<Integer> q = new LinkedList<>();

        visited[start] = true;
        q.add(start);
        boolean found = false;

        while (!q.isEmpty()) {
            int u = q.poll();
            if (u == end) {
                found = true;
                break;
            }
            for (CityMap.Edge e : map.adjList.get(u)) {
                if (!visited[e.to]) {
                    visited[e.to] = true;
                    parent[e.to] = u;
                    q.add(e.to);
                }
            }
        }

        if (!found) {
            System.out.println("No route exists between " + map.names[start] + " and " + map.names[end]);
            return;
        }

        List<String> path = new ArrayList<>();
        for (int curr = end; curr != -1; curr = parent[curr]) {
            path.add(map.names[curr]);
        }
        Collections.reverse(path);
        System.out.println("Fewest roads (" + (path.size() - 1) + " hops): " + String.join(" -> ", path));
    }
}