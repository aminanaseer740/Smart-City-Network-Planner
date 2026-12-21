# Smart City Network Planner (MetroGridPlanner)
Java console application developed for the **Data Structures Lab (CS 216L)** under instructor **Rabia Nasir**. It models a smart city road network as a weighted graph and provides six core modules for location management, connectivity analysis, fibre planning, and emergency response.

## City Graph
<img width="1344" height="756" alt="image" src="https://github.com/user-attachments/assets/c3ed3f75-9eec-4dd3-a200-586442892e2d" />



## Modules & Time Complexity

| Module | File | Algorithm / Data Structure | Time Complexity |
| :--- | :--- | :--- | :--- |
| **1. Location Directory** | `LocationDirectory.java` | Custom Hash Table (Insert / Search / Delete) | $O(1)$ average, $O(n)$ worst case |
| **2. City Map** | `CityMap.java` | Adjacency List & Adjacency Matrix | $O(V + E)$ list space / $O(V^2)$ matrix space |
| **3. Network Check** | `NetworkCheck.java` | BFS & DFS Traversal | $O(V + E)$ |
| **4. Fibre Network Planner** | `FibrePlanner.java` | Kruskal's MST / Prim's MST | $O(E \log E)$ / $O(E \log V)$ |
| **5. Emergency Dispatch** | `EmergencyDispatch.java` | Dijkstra's Shortest Path | $O((V + E) \log V)$ |
| **6. Fire Station Planner** | `FireStationPlanner.java` | Floyd-Warshall All-Pairs Shortest Path | $O(V^3)$ |

*(Note: $V$ = number of locations/vertices, $E$ = number of roads/edges.)*

## Module Output Screenshots

### 1. Location Directory
<img width="1120" height="709" alt="image" src="https://github.com/user-attachments/assets/cd06d92d-f1fd-4b99-9794-128b351a980f" />


### 2. City Map
<img width="1592" height="775" alt="image" src="https://github.com/user-attachments/assets/092ecfa9-0c28-412a-91da-2c31d8cd29c0" />


### 3. Network Check (BFS / DFS)
<img width="1744" height="433" alt="image" src="https://github.com/user-attachments/assets/a0a11585-4e31-49c8-862e-95c681f904dd" />


### 4. Fibre Network Planner (Kruskal's & Prim's)
<img width="1195" height="769" alt="image" src="https://github.com/user-attachments/assets/611fa4e2-6e4e-49d3-9112-117e760d0069" />


### 5. Emergency Dispatch (Dijkstra)
<img width="740" height="374" alt="image" src="https://github.com/user-attachments/assets/2e8260ab-d51c-49a6-b6ae-9258a811d453" />


### 6. Fire Station Planner (Floyd-Warshall)
<img width="1591" height="701" alt="image" src="https://github.com/user-attachments/assets/982e9234-1a75-4492-ba93-b0fdb3d21e3a" />

