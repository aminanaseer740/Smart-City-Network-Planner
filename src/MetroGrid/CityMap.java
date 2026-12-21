package MetroGrid;
import java.util.*;

public class CityMap {
    public static class Edge {
        public int to;
        public double weight;

        public Edge(int to, double weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    public int numLocations;
    public String[] names;
    public char[] types;
    public List<List<Edge>> adjList;
    public double[][] adjMatrix;
    public LocationDirectory directory;

    public static final double INF = 1e9;

    public CityMap(int maxCapacity) {
        names = new String[maxCapacity];
        types = new char[maxCapacity];
        adjList = new ArrayList<>();
        adjMatrix = new double[maxCapacity][maxCapacity];
        directory = new LocationDirectory(23);
        numLocations = 0;

        for (int i = 0; i < maxCapacity; i++) {
            adjList.add(new ArrayList<>());
            Arrays.fill(adjMatrix[i], INF);
            adjMatrix[i][i] = 0.0;
        }
    }

    public int addLocation(String name, char type) {
        int existing = directory.getIndex(name);
        if (existing != -1) return existing;

        int idx = numLocations++;
        names[idx] = name;
        types[idx] = type;
        directory.insert(name, type, idx);
        return idx;
    }

    public void addRoad(int u, int v, double dist) {
        if (u < 0 || v < 0 || u >= numLocations || v >= numLocations || u == v) return;
        removeRoad(u, v);
        adjList.get(u).add(new Edge(v, dist));
        adjList.get(v).add(new Edge(u, dist));
        adjMatrix[u][v] = dist;
        adjMatrix[v][u] = dist;
    }

    public boolean removeRoad(int u, int v) {
        if (u < 0 || v < 0 || u >= numLocations || v >= numLocations) return false;
        boolean removed = adjList.get(u).removeIf(e -> e.to == v);
        adjList.get(v).removeIf(e -> e.to == u);
        adjMatrix[u][v] = INF;
        adjMatrix[v][u] = INF;
        return removed;
    }

    public void displayAdjList() {
        System.out.println("\n--- Adjacency List ---");
        for (int i = 0; i < numLocations; i++) {
            System.out.print(names[i] + " (" + types[i] + ") -> ");
            for (Edge e : adjList.get(i)) {
                System.out.print(names[e.to] + "(" + e.weight + "km) ");
            }
            System.out.println();
        }
    }

    public void displayAdjMatrix() {
        System.out.println("\n--- Adjacency Matrix ---");
        System.out.printf("%-12s", "");
        for (int i = 0; i < numLocations; i++) {
            System.out.printf("%-8s", names[i].length() > 7 ? names[i].substring(0, 7) : names[i]);
        }
        System.out.println();
        for (int i = 0; i < numLocations; i++) {
            System.out.printf("%-12s", names[i].length() > 11 ? names[i].substring(0, 11) : names[i]);
            for (int j = 0; j < numLocations; j++) {
                if (adjMatrix[i][j] >= INF) System.out.printf("%-8s", "INF");
                else System.out.printf("%-8.1f", adjMatrix[i][j]);
            }
            System.out.println();
        }
    }

    public int countRoads() {
        int sum = 0;
        for (int i = 0; i < numLocations; i++) sum += adjList.get(i).size();
        return sum / 2;
    }

    public void showStats() {
        int maxDeg = -1;
        int busiest = -1;
        for (int i = 0; i < numLocations; i++) {
            if (adjList.get(i).size() > maxDeg) {
                maxDeg = adjList.get(i).size();
                busiest = i;
            }
        }
        System.out.println("\n--- City Statistics ---");
        System.out.println("Total Locations: " + numLocations);
        System.out.println("Total Roads: " + countRoads());
        if (busiest != -1) {
            System.out.println("Busiest Junction: " + names[busiest] + " (" + maxDeg + " roads)");
        }
    }

    public void printLocationDetails(String name) {
        LocationDirectory.LocationEntry entry = directory.search(name);
        if (entry == null) {
            System.out.println("Location not found.");
            return;
        }
        System.out.println("Name: " + entry.name);
        System.out.println("Type: " + (entry.type == 'H' ? "Hospital" : "Normal"));
        System.out.print("Connected Roads: ");
        for (Edge e : adjList.get(entry.index)) {
            System.out.print(names[e.to] + " (" + e.weight + " km)  ");
        }
        System.out.println();
    }
}