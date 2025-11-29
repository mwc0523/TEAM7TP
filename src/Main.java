import java.io.*;
import java.util.*;

public class Main {
    static int n;
    static int[][] graph;
    static boolean[] visited;
    static StringBuilder sb = new StringBuilder();

    public static void main(String[] args) throws Exception {
        BufferedReader br1 = new BufferedReader(new FileReader("input1.txt"));
        int idx = 1;
        sb.append("1. 그래프 탐방 수행 결과\n\n");
        while (true) {
            String line = br1.readLine();
            if (line == null) break;
            n = Integer.parseInt(line.trim());
            graph = new int[n + 1][n + 1];

            for (int i = 1; i <= n; i++) {
                StringTokenizer st = new StringTokenizer(br1.readLine());
                int v = Integer.parseInt(st.nextToken());
                while (st.hasMoreTokens()) {
                    int adj = Integer.parseInt(st.nextToken());
                    graph[v][adj] = 1;
                }
            }
            sb.append("그래프 [" + idx + "]\n----------------------------\n");
            sb.append("깊이 우선 탐색\n");
            visited = new boolean[n + 1];
            dfs(1);
            sb.append("\n");
            sb.append("너비 우선 탐색\n");
            bfs(1);
            sb.append("\n============================\n\n");
            idx++;
        }
        br1.close();

        BufferedReader br2 = new BufferedReader(new FileReader("input2.txt"));
        sb.append("2. 최단 경로 구하기 수행 결과\n\n");
        idx = 1;
        while (true) {
            String line = br2.readLine();
            if (line == null) break;
            n = Integer.parseInt(line.trim());
            graph = new int[n + 1][n + 1];
            for (int i = 1; i <= n; i++) {
                StringTokenizer st = new StringTokenizer(br2.readLine());
                int v = Integer.parseInt(st.nextToken());
                while (st.hasMoreTokens()) {
                    int adj = Integer.parseInt(st.nextToken());
                    int w = Integer.parseInt(st.nextToken());
                    graph[v][adj] = w;
                }
            }
            sb.append("그래프 [" + idx + "]\n----------------------------\n");
            sb.append("시작점: 1\n");
            dijkstra();
            sb.append("=========================\n\n");
            idx++;
        }
        br2.close();

        System.out.print(sb.toString());
    }

    static void dfs(int x) {
        visited[x] = true;
        sb.append(x);
        boolean first = true;
        for (int i = 1; i <= n; i++) {
            if (graph[x][i] == 1 && !visited[i]) {
                sb.append(" – ");
                dfs(i);
                first = false;
            }
        }
        if (first) return;
    }

    static void bfs(int start) {
        boolean[] check = new boolean[n + 1];
        Queue<Integer> q = new LinkedList<>();
        q.add(start);
        check[start] = true;
        sb.append(start);
        while (!q.isEmpty()) {
            int x = q.poll();
            for (int i = 1; i <= n; i++) {
                if (graph[x][i] == 1 && !check[i]) {
                    sb.append(" – " + i);
                    check[i] = true;
                    q.add(i);
                }
            }
        }
    }

    static void dijkstra() {
        int[] dist = new int[n + 1];
        int[] prev = new int[n + 1];
        boolean[] check = new boolean[n + 1];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[1] = 0;

        for (int k = 1; k <= n; k++) {
            int min = Integer.MAX_VALUE;
            int x = -1;
            for (int i = 1; i <= n; i++) {
                if (!check[i] && dist[i] < min) {
                    min = dist[i];
                    x = i;
                }
            }
            if (x == -1) break;
            check[x] = true;
            for (int i = 1; i <= n; i++) {
                if (graph[x][i] > 0 && dist[i] > dist[x] + graph[x][i]) {
                    dist[i] = dist[x] + graph[x][i];
                    prev[i] = x;
                }
            }
        }

        for (int i = 2; i <= n; i++) {
            sb.append("정점 [" + i + "]: ");
            printPath(prev, i);
            sb.append(", 길이: " + dist[i] + "\n");
        }
    }

    static void printPath(int[] prev, int x) {
        Stack<Integer> st = new Stack<>();
        st.push(x);
        while (prev[x] != 0) {
            st.push(prev[x]);
            x = prev[x];
        }
        sb.append(st.pop());
        while (!st.isEmpty()) sb.append(" – " + st.pop());
    }
}
