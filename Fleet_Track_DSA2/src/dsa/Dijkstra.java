package dsa;

import java.util.Arrays;

public class Dijkstra {

    static int[][] graph = {
        {0, 4, 0, 0, 0},
        {4, 0, 8, 0, 0},
        {0, 8, 0, 7, 2},
        {0, 0, 7, 0, 9},
        {0, 0, 2, 9, 0}
    };

    static int V = 5;

    public int shortestRoute(int src, int dest) {

        int[]     dist    = new int[V];
        boolean[] visited = new boolean[V];

        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[src] = 0;

        for (int count = 0; count < V - 1; count++) {
            int u = minDistance(dist, visited);
            visited[u] = true;

            for (int v = 0; v < V; v++) {
                if (!visited[v]
                    && graph[u][v] != 0
                    && dist[u] != Integer.MAX_VALUE
                    && dist[u] + graph[u][v] < dist[v]) {

                    dist[v] = dist[u] + graph[u][v];
                }
            }
        }

        System.out.println("\n--- Dijkstra Shortest Route ---");
        if (dist[dest] == Integer.MAX_VALUE) {
            System.out.println("No path found from " + src + " to " + dest + ".");
            return -1;
        }
        System.out.println("From Node " + src + " to Node " + dest
                + " => Shortest distance = " + dist[dest]);
        return dist[dest];
    }

    private int minDistance(int[] dist, boolean[] visited) {
        int min = Integer.MAX_VALUE, minIdx = -1;
        for (int v = 0; v < V; v++) {
            if (!visited[v] && dist[v] <= min) {
                min    = dist[v];
                minIdx = v;
            }
        }
        return minIdx;
    }
}
