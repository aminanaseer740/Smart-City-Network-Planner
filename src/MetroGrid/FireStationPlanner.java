package MetroGrid;
import java.util.*;

public class FireStationPlanner {

    public static void runFloydWarshall(CityMap map, int src, int dest) {
        int n = map.numLocations;
        double[][] dist = new double[n][n];
        int[][] next = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = map.adjMatrix[i][j];
                if (i != j && map.adjMatrix[i][j] < CityMap.INF) next[i][j] = j;
                else next[i][j] = -1;
            }
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        System.out.println("\n--- All-Pairs Shortest Distance Table (Floyd-Warshall) ---");
        System.out.printf("%-12s", "");
        for (int i = 0; i < n; i++) {
            System.out.printf("%-8s", map.names[i].length() > 7 ? map.names[i].substring(0, 7) : map.names[i]);
        }
        System.out.println();
        for (int i = 0; i < n; i++) {
            System.out.printf("%-12s", map.names[i].length() > 11 ? map.names[i].substring(0, 11) : map.names[i]);
            for (int j = 0; j < n; j++) {
                if (dist[i][j] >= CityMap.INF) System.out.printf("%-8s", "INF");
                else System.out.printf("%-8.1f", dist[i][j]);
            }
            System.out.println();
        }

        if (src != -1 && dest != -1) {
            if (next[src][dest] == -1) {
                System.out.println("\nNo path between " + map.names[src] + " and " + map.names[dest]);
            } else {
                List<String> path = new ArrayList<>();
                int curr = src;
                path.add(map.names[curr]);
                while (curr != dest) {
                    curr = next[curr][dest];
                    path.add(map.names[curr]);
                }
                System.out.printf("%nShortest Path: %s (%.1f km)%n", String.join(" -> ", path), dist[src][dest]);
            }
        }

        int bestLoc = -1;
        double bestEccentricity = CityMap.INF;
        for (int i = 0; i < n; i++) {
            double maxDist = 0;
            for (int j = 0; j < n; j++) {
                if (dist[i][j] > maxDist) maxDist = dist[i][j];
            }
            if (maxDist < bestEccentricity) {
                bestEccentricity = maxDist;
                bestLoc = i;
            }
        }

        if (bestLoc != -1) {
            System.out.printf("%nRecommended Fire Station Location: %s (farthest distance to any location: %.1f km)%n",
                    map.names[bestLoc], bestEccentricity);
        }
    }
}