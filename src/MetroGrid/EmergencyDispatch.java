package MetroGrid;
import java.util.*;

public class EmergencyDispatch {

    public static class DispatchResult {
        public int hospitalIndex;
        public double distance;
        public List<String> path;

        DispatchResult(int hospitalIndex, double distance, List<String> path) {
            this.hospitalIndex = hospitalIndex;
            this.distance = distance;
            this.path = path;
        }
    }

    public static DispatchResult findNearestHospital(CityMap map, int target) {
        int n = map.numLocations;
        double[] dist = new double[n];
        int[] parent = new int[n];
        boolean[] visited = new boolean[n];
        Arrays.fill(dist, CityMap.INF);
        Arrays.fill(parent, -1);

        dist[target] = 0.0;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> dist[a[0]]));
        pq.add(new int[]{target});

        while (!pq.isEmpty()) {
            int u = pq.poll()[0];
            if (visited[u]) continue;
            visited[u] = true;

            for (CityMap.Edge e : map.adjList.get(u)) {
                if (!visited[e.to] && dist[u] + e.weight < dist[e.to]) {
                    dist[e.to] = dist[u] + e.weight;
                    parent[e.to] = u;
                    pq.add(new int[]{e.to});
                }
            }
        }

        int bestHospital = -1;
        double minDist = CityMap.INF;
        for (int i = 0; i < n; i++) {
            if (map.types[i] == 'H' && dist[i] < minDist) {
                minDist = dist[i];
                bestHospital = i;
            }
        }

        if (bestHospital == -1) return null;

        List<String> path = new ArrayList<>();
        for (int curr = bestHospital; curr != -1; curr = parent[curr]) {
            path.add(map.names[curr]);
        }
        return new DispatchResult(bestHospital, minDist, path);
    }

    public static void dispatch(CityMap map, int target, int closeU, int closeV) {
        DispatchResult initial = findNearestHospital(map, target);
        if (initial == null) {
            System.out.println("ERROR: Location " + map.names[target] + " cannot be reached by any hospital!");
            return;
        }

        System.out.printf("Nearest Hospital Route: %s : %.1f km%n",
                String.join(" -> ", initial.path), initial.distance);

        if (closeU != -1 && closeV != -1) {
            double originalWeight = map.adjMatrix[closeU][closeV];
            if (originalWeight >= CityMap.INF) {
                System.out.println("That road does not exist.");
                return;
            }
            map.removeRoad(closeU, closeV);
            System.out.println("Road closed between " + map.names[closeU] + " and " + map.names[closeV]);

            DispatchResult after = findNearestHospital(map, target);
            if (after == null) {
                System.out.println("ALERT: Location is now unreachable after closing that road!");
            } else {
                double diff = after.distance - initial.distance;
                System.out.printf("New Route: %s : %.1f km (+%.1f km longer)%n",
                        String.join(" -> ", after.path), after.distance, diff);
            }
            map.addRoad(closeU, closeV, originalWeight);
        }
    }
}