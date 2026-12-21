package MetroGrid;
import java.util.*;

public class FibrePlanner {

    static class Road implements Comparable<Road> {
        int u, v;
        double weight;

        Road(int u, int v, double weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }

        @Override
        public int compareTo(Road o) {
            return Double.compare(this.weight, o.weight);
        }
    }

    // Custom Disjoint Set (Union-Find)
    static class DisjointSet {
        int[] parent, rank;

        DisjointSet(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
        }

        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]);
            return parent[x];
        }

        boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false;
            if (rank[ra] < rank[rb]) parent[ra] = rb;
            else if (rank[ra] > rank[rb]) parent[rb] = ra;
            else {
                parent[rb] = ra;
                rank[ra]++;
            }
            return true;
        }
    }

    // Custom Min-Heap for Prim's Algorithm
    static class MinHeap {
        private List<Road> heap = new ArrayList<>();

        boolean isEmpty() {
            return heap.isEmpty();
        }

        void push(Road r) {
            heap.add(r);
            int i = heap.size() - 1;
            while (i > 0) {
                int p = (i - 1) / 2;
                if (heap.get(i).weight < heap.get(p).weight) {
                    Collections.swap(heap, i, p);
                    i = p;
                } else break;
            }
        }

        Road pop() {
            if (heap.isEmpty()) return null;
            Road min = heap.get(0);
            Road last = heap.remove(heap.size() - 1);
            if (!heap.isEmpty()) {
                heap.set(0, last);
                heapify(0);
            }
            return min;
        }

        private void heapify(int i) {
            int n = heap.size();
            int smallest = i, l = 2 * i + 1, r = 2 * i + 2;
            if (l < n && heap.get(l).weight < heap.get(smallest).weight) smallest = l;
            if (r < n && heap.get(r).weight < heap.get(smallest).weight) smallest = r;
            if (smallest != i) {
                Collections.swap(heap, i, smallest);
                heapify(smallest);
            }
        }
    }

    public static void runKruskal(CityMap map) {
        System.out.println("\n--- Kruskal's Algorithm (Union-Find) ---");
        List<Road> roads = new ArrayList<>();
        for (int u = 0; u < map.numLocations; u++) {
            for (CityMap.Edge e : map.adjList.get(u)) {
                if (u < e.to) roads.add(new Road(u, e.to, e.weight));
            }
        }
        Collections.sort(roads);

        DisjointSet ds = new DisjointSet(map.numLocations);
        double total = 0.0;

        for (Road r : roads) {
            if (ds.union(r.u, r.v)) {
                System.out.printf("ACCEPTED: %s - %s (%.1f km) -> connects two separate sets%n",
                        map.names[r.u], map.names[r.v], r.weight);
                total += r.weight;
            } else {
                System.out.printf("REJECTED: %s - %s (%.1f km) -> would form a cycle%n",
                        map.names[r.u], map.names[r.v], r.weight);
            }
        }

        System.out.printf("Kruskal Total Cable Length: %.2f km%n", total);
    }

    public static void runPrim(CityMap map, int start) {
        System.out.println("\n--- Prim's Algorithm (Custom Min-Heap) from " + map.names[start] + " ---");
        boolean[] visited = new boolean[map.numLocations];
        MinHeap pq = new MinHeap();
        visited[start] = true;

        for (CityMap.Edge e : map.adjList.get(start)) {
            pq.push(new Road(start, e.to, e.weight));
        }

        double total = 0.0;
        while (!pq.isEmpty()) {
            Road r = pq.pop();
            if (visited[r.v]) continue;
            visited[r.v] = true;
            total += r.weight;
            System.out.printf("SELECTED: %s - %s (%.1f km)%n",
                    map.names[r.u], map.names[r.v], r.weight);

            for (CityMap.Edge e : map.adjList.get(r.v)) {
                if (!visited[e.to]) {
                    pq.push(new Road(r.v, e.to, e.weight));
                }
            }
        }

        System.out.printf("Prim Total Cable Length: %.2f km%n", total);
    }
}