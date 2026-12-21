package MetroGrid;
import java.io.*;
import java.util.*;

public class Main {
    private static final String PROJECT_NAME = "MetroGrid Smart City Planner";

    public static void main(String[] args) {
        CityMap map = new CityMap(100);
        loadCity("data/city.txt", map);

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n==========================================");
            System.out.println("  " + PROJECT_NAME);
            System.out.println("==========================================");
            System.out.println("1. Location Directory (Hashing)");
            System.out.println("2. City Map (Graph Representation)");
            System.out.println("3. Network Check (BFS & DFS)");
            System.out.println("4. Fibre Network Planner (Kruskal & Prim)");
            System.out.println("5. Emergency Dispatch (Dijkstra)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            System.out.print("Choose module: ");

            if (!sc.hasNextInt()) {
                sc.nextLine();
                System.out.println("Please enter a valid number.");
                continue;
            }
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("  a) Search location   b) Add location   c) Delete location   d) Display hash table");
                    String sub1 = sc.nextLine().trim().toLowerCase();
                    if (sub1.equals("a")) {
                        System.out.print("Enter location name: ");
                        map.printLocationDetails(sc.nextLine().trim());
                    } else if (sub1.equals("b")) {
                        System.out.print("Enter name and type (H/N): ");
                        String[] parts = sc.nextLine().trim().split("\\s+");
                        if (parts.length >= 2) {
                            map.addLocation(parts[0], parts[1].toUpperCase().charAt(0));
                            System.out.println("Location added.");
                        } else {
                            System.out.println("Invalid input. Example: City_Clinic H");
                        }
                    } else if (sub1.equals("c")) {
                        System.out.print("Enter location name to delete from directory: ");
                        System.out.println(map.directory.delete(sc.nextLine().trim()) ? "Deleted." : "Not found.");
                    } else if (sub1.equals("d")) {
                        map.directory.displayHashTable();
                    }
                    break;

                case 2:
                    map.displayAdjList();
                    map.displayAdjMatrix();
                    map.showStats();
                    break;

                case 3:
                    System.out.print("Enter start location for BFS/DFS: ");
                    int s3 = map.directory.getIndex(sc.nextLine().trim());
                    if (s3 != -1) {
                        NetworkCheck.bfs(map, s3);
                        NetworkCheck.dfs(map, s3);
                    } else {
                        System.out.println("Invalid location.");
                    }
                    NetworkCheck.checkConnectivity(map);
                    System.out.print("Enter two locations for fewest roads (space-separated): ");
                    String[] pair = sc.nextLine().trim().split("\\s+");
                    if (pair.length >= 2) {
                        int u3 = map.directory.getIndex(pair[0]);
                        int v3 = map.directory.getIndex(pair[1]);
                        if (u3 != -1 && v3 != -1) {
                            NetworkCheck.fewestRoads(map, u3, v3);
                        } else {
                            System.out.println("One or both locations not found.");
                        }
                    }
                    break;

                case 4:
                    FibrePlanner.runKruskal(map);
                    System.out.print("Enter central office location for Prim's: ");
                    int startPrim = map.directory.getIndex(sc.nextLine().trim());
                    if (startPrim != -1) {
                        FibrePlanner.runPrim(map, startPrim);
                    } else {
                        System.out.println("Invalid location.");
                    }
                    break;

                case 5:
                    System.out.print("Enter emergency location: ");
                    int target = map.directory.getIndex(sc.nextLine().trim());
                    if (target == -1) {
                        System.out.println("Invalid location.");
                        break;
                    }
                    System.out.print("Close a road? Enter two locations (or press Enter to skip): ");
                    String closeLine = sc.nextLine().trim();
                    if (closeLine.isEmpty()) {
                        EmergencyDispatch.dispatch(map, target, -1, -1);
                    } else {
                        String[] c = closeLine.split("\\s+");
                        if (c.length >= 2) {
                            EmergencyDispatch.dispatch(map, target,
                                    map.directory.getIndex(c[0]), map.directory.getIndex(c[1]));
                        } else {
                            System.out.println("Invalid road input.");
                        }
                    }
                    break;

                case 6:
                    System.out.print("Enter two locations for shortest path (or press Enter for table only): ");
                    String fwLine = sc.nextLine().trim();
                    if (fwLine.isEmpty()) {
                        FireStationPlanner.runFloydWarshall(map, -1, -1);
                    } else {
                        String[] f = fwLine.split("\\s+");
                        if (f.length >= 2) {
                            FireStationPlanner.runFloydWarshall(map,
                                    map.directory.getIndex(f[0]), map.directory.getIndex(f[1]));
                        } else {
                            System.out.println("Invalid pair input.");
                        }
                    }
                    break;

                case 0:
                    System.out.println("Exiting...");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void loadCity(String preferredPath, CityMap map) {
        File found = findOrCreateCityFile(preferredPath);
        if (found == null) {
            System.out.println("ERROR: Could not find or create " + preferredPath);
            return;
        }

        try (Scanner file = new Scanner(found)) {
            int n = file.nextInt();
            int m = file.nextInt();
            for (int i = 0; i < n; i++) {
                String name = file.next();
                char type = file.next().toUpperCase().charAt(0);
                map.addLocation(name, type);
            }
            for (int i = 0; i < m; i++) {
                String from = file.next();
                String to = file.next();
                double dist = file.nextDouble();
                int u = map.directory.getIndex(from);
                int v = map.directory.getIndex(to);
                map.addRoad(u, v, dist);
            }
            System.out.println("Loaded " + n + " locations and " + m + " roads from " + found.getPath());
        } catch (Exception e) {
            System.out.println("ERROR reading " + found.getPath() + ": " + e.getMessage());
        }
    }

    private static File findOrCreateCityFile(String preferredPath) {
        List<File> bases = new ArrayList<>();
        bases.add(new File("."));
        try {
            File classDir = new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            bases.add(classDir.isFile() ? classDir.getParentFile() : classDir);
        } catch (Exception ignored) {
        }

        for (File base : bases) {
            File curr = base;
            for (int depth = 0; depth < 6 && curr != null; depth++) {
                File candidate = new File(curr, preferredPath);
                if (candidate.exists() && candidate.isFile()) {
                    return candidate;
                }
                File nested = new File(curr, "MetroGridPlanner/" + preferredPath);
                if (nested.exists() && nested.isFile()) {
                    return nested;
                }
                curr = curr.getParentFile();
            }
        }

        try {
            File target = new File(preferredPath);
            if (target.getParentFile() != null) {
                target.getParentFile().mkdirs();
            }
            try (PrintWriter out = new PrintWriter(target)) {
                out.println("15 25");
                out.println("Central_Hospital H");
                out.println("Sector_A N");
                out.println("Sector_B N");
                out.println("Sector_C N");
                out.println("Market_Main N");
                out.println("University N");
                out.println("City_Clinic H");
                out.println("Tech_Park N");
                out.println("Train_Station N");
                out.println("Airport N");
                out.println("Park_View N");
                out.println("Old_Town N");
                out.println("Trauma_Center H");
                out.println("Industrial_Zone N");
                out.println("Stadium N");
                out.println("Central_Hospital Sector_A 2.1");
                out.println("Sector_A Sector_B 2.8");
                out.println("Sector_B Market_Main 1.5");
                out.println("Central_Hospital University 4.0");
                out.println("University Market_Main 2.2");
                out.println("University City_Clinic 1.2");
                out.println("City_Clinic Market_Main 3.0");
                out.println("Sector_A University 3.6");
                out.println("Sector_B Sector_C 2.5");
                out.println("Sector_C Tech_Park 3.1");
                out.println("Tech_Park Airport 5.4");
                out.println("Market_Main Train_Station 1.9");
                out.println("Train_Station Park_View 2.7");
                out.println("Park_View Old_Town 3.3");
                out.println("Old_Town Trauma_Center 2.0");
                out.println("Trauma_Center Industrial_Zone 4.2");
                out.println("Industrial_Zone Stadium 3.5");
                out.println("Stadium Sector_C 2.9");
                out.println("Airport Industrial_Zone 6.0");
                out.println("Central_Hospital Old_Town 4.5");
                out.println("City_Clinic Park_View 2.4");
                out.println("Tech_Park Train_Station 3.8");
                out.println("Sector_A Trauma_Center 5.1");
                out.println("Market_Main Stadium 4.1");
                out.println("University Old_Town 3.9");
            }
            return target;
        } catch (Exception ignored) {
            return null;
        }
    }
}