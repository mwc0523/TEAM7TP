import java.io.*;
import java.util.*;

/*
 * ============================================================
 * Discrete Mathematics Team Project | TEAM 7
 * ------------------------------------------------------------
 * Main.java
 * 기능
 *  - 인접 행렬 기반 그래프 표현
 *  - DFS / BFS 그래프 탐방
 *  - Dijkstra 최단 경로 탐색
 *
 * 입력 파일
 *  - input1.txt : 그래프 탐방(DFS, BFS)
 *  - input2.txt : 최단 경로(Dijkstra)
 *
 * 실행 환경
 *  - Java SE
 *
 * @since 2025-2
 * @author
 *  - 이승표
 *  - 이지환
 *  - 조민우
 *  - 정현진
 * ============================================================
 */


public class Main {
    static int n;// n은 그래프 정점 수
    static int[][] graph;// 인접 행렬
    static boolean[] visited; // DFS 방문 체크

    // 모든 출력 결과를 저장할 StringBuilder
    static StringBuilder sb = new StringBuilder();

    public static void main(String[] args) throws Exception {
        /*
         * ============================
         * [1] 그래프 탐방 수행 | DFS, BFS
         * - input1.txt
         * - 여러 개의 그래프가 연속해서 입력될 수 있음
         * - 각 그래프에 대해 DFS → BFS 순서로 출력
         * ============================
         */
        BufferedReader br1 = new BufferedReader(
                new InputStreamReader(new FileInputStream("input1.txt"))
        );
        sb.append("1. 그래프 탐방 수행 결과\n\n");

        String line;
        int idx = 1;

        while (true) {
            line = br1.readLine();
            if (line == null) break;

            line = line.trim();
            if (line.isEmpty()) continue;

            n = Integer.parseInt(line);
            graph = new int[n + 1][n + 1];

            /*
             * 각 정점의 인접 정점 정보 입력
             */
            for (int i = 1; i <= n; i++) {
                String row = br1.readLine();
                if (row == null) return;

                StringTokenizer st = new StringTokenizer(row);
                int v = Integer.parseInt(st.nextToken());

                // 인접 정점 정보를 인접 행렬에 저장
                while (st.hasMoreTokens()) {
                    int adj = Integer.parseInt(st.nextToken());
                    graph[v][adj] = 1;
                }
            }

            sb.append("그래프 [" + idx + "]\n");
            sb.append("----------------------------\n");

            /*
             * [DFS 수행]
             * - 깊이 우선 탐색은 재귀 호출 방식 사용
             * - 시작 정점은 항상 1
             */
            sb.append("깊이 우선 탐색\n");
            visited = new boolean[n + 1];
            dfs(1);
            sb.append("\n");

            /*
             * [BFS 수행]
             * - 큐 사용
             * - 그래프 전체 너비 기준 순차 탐색
             */
            sb.append("너비 우선 탐색\n");
            bfs(1);
            sb.append("\n");

            sb.append("============================\n\n");
            idx++;
        }
        br1.close();

        /*
         * ============================
         * [2] 최단 경로 구하기 | Dijkstra
         * - input2.txt
         * - 시작 정점 1에서 모든 정점까지 최단 거리 출력
         * - 경로 길이가 같을 경우 기존 경로 유지
         * ============================
         */

        BufferedReader br2 = new BufferedReader(
                new InputStreamReader(new FileInputStream("input2.txt"))
        );

        sb.append("2. 최단 경로 구하기 수행 결과\n\n");

        idx = 1;

        while (true) {
            line = br2.readLine();
            if (line == null) break;

            line = line.trim();
            if (line.isEmpty()) continue;

            n = Integer.parseInt(line);
            graph = new int[n + 1][n + 1];

            for (int i = 1; i <= n; i++) {
                String row = br2.readLine();
                if (row == null) return;

                StringTokenizer st = new StringTokenizer(row);
                int v = Integer.parseInt(st.nextToken());

                /*
                 * 쌍 단위로 입력되므로
                 * countTokens() >= 2 조건을 사용하여 입력 안정성 확보
                 */
                while (st.countTokens() >= 2) {
                    int adj = Integer.parseInt(st.nextToken());
                    int w = Integer.parseInt(st.nextToken());
                    graph[v][adj] = w;
                }
            }
            sb.append("그래프 [" + idx + "]\n");
            sb.append("----------------------------\n");
            sb.append("시작점: 1\n");

            dijkstra();

            sb.append("=========================\n\n");
            idx++;
        }
        br2.close();

        System.out.print(sb.toString());
    }

    /*
     * ============================
     * [3] DFS (깊이 우선 탐색)
     * - 재귀 방식
     * - 그래프 탐방 알고리즘 구현
     * ============================
     */
    static void dfs(int x) {
        visited[x] = true;
        sb.append(x);

        for (int i = 1; i <= n; i++) {
            if (graph[x][i] == 1 && !visited[i]) {
                sb.append(" – ");
                dfs(i);
            }
        }
    }

    /*
     * ============================
     * [3] BFS (너비 우선 탐색)
     * - Queue 자료구조 사용
     * - 그래프 탐방 알고리즘 구현
     * ============================
     */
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

    /*
     * ============================
     * [4] Dijkstra 최단 경로 알고리즘
     * - 인접 행렬 기반 구현
     * - 경로 길이가 같은 경우 (< 조건)만 갱신
     *
     * [오버플로우 방지 개선]
     * dist[x]가 Integer.MAX_VALUE일 경우
     * dist[x] + graph[x][i] 연산 시 오버플로우가 발생할 수 있으므로
     * dist[x] != Integer.MAX_VALUE 조건을 반드시 추가하여 안전하게 처리함
     * ============================
     */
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
                if (graph[x][i] > 0
                        && dist[x] != Integer.MAX_VALUE
                        && dist[i] > dist[x] + graph[x][i]) {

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

    /*
     * ============================
     * 최단 경로 출력 함수
     * - prev 배열을 스택으로 역추적하여
     *   시작 정점(1)부터 목적 정점까지 출력
     * ============================
     */
    static void printPath(int[] prev, int x) {
        Stack<Integer> st = new Stack<>();
        st.push(x);

        while (prev[x] != 0) {
            st.push(prev[x]);
            x = prev[x];
        }

        sb.append(st.pop());
        while (!st.isEmpty()) {
            sb.append(" – " + st.pop());
        }
    }
}
