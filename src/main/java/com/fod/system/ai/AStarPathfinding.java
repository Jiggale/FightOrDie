package com.fod.system.ai;

import java.util.*;

/**
 * A* 寻路算法 - 用于怪物AI和NPC移动
 * <p>
 * 核心要素：
 * - 启发式搜索：g(n) + h(n) 最小化路径代价
 * - 曼哈顿距离作为启发函数
 * - 开放/关闭列表优化搜索效率
 * - 支持8方向移动（含对角线）
 * <p>
 * 时间复杂度: O(b^d) 实际性能由启发函数质量决定
 * 空间复杂度: O(b^d) 可通过IDA*优化
 */
public class AStarPathfinding {

    /** 网格节点 */
    public static class Node implements Comparable<Node> {
        public final int x, y;
        public int g;  // 起点到该节点的实际代价
        public int h;  // 启发式估计代价
        public int f;  // g + h
        public Node parent;

        public Node(int x, int y) {
            this.x = x;
            this.y = y;
            this.g = 0;
            this.h = 0;
            this.f = 0;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.f, other.f);
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Node node)) return false;
            return x == node.x && y == node.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "(" + x + "," + y + ")";
        }
    }

    private final boolean[][] walkable; // true表示可行走
    private final int width, height;
    private final double heuristicWeight;

    // 8方向移动（对角线代价为14，直线为10）
    private static final int[][] DIRS = {
            {0, 1}, {0, -1}, {1, 0}, {-1, 0},      // 四方向
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}     // 对角线
    };
    private static final int STRAIGHT_COST = 10;
    private static final int DIAGONAL_COST = 14;

    public AStarPathfinding(boolean[][] walkable, double heuristicWeight) {
        this.walkable = walkable;
        this.width = walkable[0].length;
        this.height = walkable.length;
        this.heuristicWeight = heuristicWeight;
    }

    public AStarPathfinding(boolean[][] walkable) {
        this(walkable, 1.2);
    }

    /**
     * 寻路主方法 - A*算法核心实现
     *
     * @param startX 起点x
     * @param startY 起点y
     * @param endX   终点x
     * @param endY   终点y
     * @return 路径节点列表（从起点到终点），无路返回空列表
     */
    public List<Node> findPath(int startX, int startY, int endX, int endY) {
        if (!isValid(startX, startY) || !isValid(endX, endY)) {
            return Collections.emptyList();
        }
        if (!walkable[startY][startX] || !walkable[endY][endX]) {
            return Collections.emptyList();
        }

        // 优先队列（开放列表）
        PriorityQueue<Node> openList = new PriorityQueue<>();
        // 已访问节点（关闭列表）
        Set<Node> closedSet = new HashSet<>();
        // 节点映射
        Map<String, Node> nodeMap = new HashMap<>();

        Node startNode = getOrCreateNode(nodeMap, startX, startY);
        startNode.g = 0;
        startNode.h = heuristic(startX, startY, endX, endY);
        startNode.f = startNode.g + startNode.h;
        openList.add(startNode);

        int iterations = 0;
        int maxIterations = width * height; // 防止无限循环

        while (!openList.isEmpty() && iterations < maxIterations) {
            Node current = openList.poll();
            iterations++;

            // 到达终点
            if (current.x == endX && current.y == endY) {
                return reconstructPath(current);
            }

            closedSet.add(current);

            // 探索邻居节点
            for (int[] dir : DIRS) {
                int nx = current.x + dir[0];
                int ny = current.y + dir[1];

                if (!isValid(nx, ny) || !walkable[ny][nx]) continue;

                Node neighbor = getOrCreateNode(nodeMap, nx, ny);
                if (closedSet.contains(neighbor)) continue;

                boolean isDiagonal = dir[0] != 0 && dir[1] != 0;

                // 对角线剪枝：如果对角线的两个直方向都不可走，则不能走对角线
                if (isDiagonal && !walkable[current.y + dir[1]][current.x]
                        && !walkable[current.y][current.x + dir[0]]) {
                    continue;
                }

                int moveCost = isDiagonal ? DIAGONAL_COST : STRAIGHT_COST;
                int tentativeG = current.g + moveCost;

                if (tentativeG < neighbor.g || !openList.contains(neighbor)) {
                    neighbor.parent = current;
                    neighbor.g = tentativeG;
                    neighbor.h = heuristic(nx, ny, endX, endY);
                    neighbor.f = neighbor.g + neighbor.h;

                    if (!openList.contains(neighbor)) {
                        openList.add(neighbor);
                    }
                }
            }
        }

        return Collections.emptyList(); // 无路可走
    }

    /** 回溯路径 */
    private List<Node> reconstructPath(Node end) {
        List<Node> path = new ArrayList<>();
        Node current = end;
        while (current != null) {
            path.add(current);
            current = current.parent;
        }
        Collections.reverse(path);
        return path;
    }

    /** 曼哈顿距离启发函数 */
    private int heuristic(int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x1 - x2);
        int dy = Math.abs(y1 - y2);
        // 使用对角线距离（更准确）
        return (int) (STRAIGHT_COST * (dx + dy) + (DIAGONAL_COST - 2 * STRAIGHT_COST) * Math.min(dx, dy));
    }

    private boolean isValid(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    private Node getOrCreateNode(Map<String, Node> map, int x, int y) {
        String key = x + "," + y;
        return map.computeIfAbsent(key, k -> new Node(x, y));
    }

    /** 可视化寻路结果 */
    public String visualizePath(List<Node> path, int startX, int startY, int endX, int endY) {
        char[][] grid = new char[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = walkable[y][x] ? '.' : '#';
            }
        }

        Set<String> pathSet = new HashSet<>();
        if (path != null) {
            for (Node n : path) {
                pathSet.add(n.x + "," + n.y);
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (x == startX && y == startY) sb.append('S');
                else if (x == endX && y == endY) sb.append('E');
                else if (pathSet.contains(x + "," + y)) sb.append('*');
                else sb.append(grid[y][x]);
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
