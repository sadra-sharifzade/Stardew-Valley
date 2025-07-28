package com.stardewValley.client.controllers;

import com.stardewValley.models.*;
import com.stardewValley.models.livingThing.NPC;

import java.util.*;

import static com.stardewValley.client.views.GameView.batch;

public class NPCController {
    public static Game game;
    public static Player player;

    public NPCController(Game game, Player player) {
        NPCController.game = game;
        NPCController.player = player;
    }

    public static void updateHour() {
        if (game.getDateAndTime().getTime() == 9) {
            for (NPC npc : NPC.values()) {
                npc.setX(npc.getHomeX());
                npc.setY(npc.getHomeY());
            }
        } else if (game.getDateAndTime().getTime() == 22) {
            for (NPC npc : NPC.values()) {
                npc.setX(npc.getHomeX());
                npc.setY(npc.getHomeY());
            }
        } else if (game.getDateAndTime().getTime() %2==0) {
            for (NPC npc : NPC.values()) {
                npc.setDestinationPath(findPath(npc.getX(), npc.getY(), npc.getWorkX(), npc.getWorkY()));
            }
        } else {
            for (NPC npc : NPC.values()) {
                npc.setDestinationPath(findPath(npc.getX(), npc.getY(), npc.getEtcX(), npc.getEtcY()));
            }
        }
    }

    public void update(float delta) {
        for (NPC npc : NPC.values()) {
            npc.update(delta);
        }
    }

    public static List<int[]> findPath(int startX, int startY, int goalX, int goalY) {
        GameMap map = ClientGameController.game.getGameMap();
        boolean[][] visited = new boolean[100][100];
        int[][][] parent = new int[100][100][2];
        int[][] gScore = new int[100][100];

        for (int i = 0; i < 100; i++) {
            Arrays.fill(gScore[i], Integer.MAX_VALUE);
        }
        gScore[startY][startX] = 0;

        PriorityQueue<int[]> openSet = new PriorityQueue<>(Comparator.comparingInt(a -> a[2]));
        openSet.add(new int[]{startY, startX, heuristic(startY, startX, goalY, goalX)});

        int[][] directions = {
            {0, -1}, {0, 1}, {-1, 0}, {1, 0}
        };

        boolean found = false;

        while (!openSet.isEmpty()) {
            int[] current = openSet.poll();
            int cy = current[0], cx = current[1];

            if (visited[cy][cx]) continue;
            visited[cy][cx] = true;

            if (cy == goalY && cx == goalX) {
                found = true;
                break;
            }
            for (int[] dir : directions) {
                int ny = cy + dir[0];
                int nx = cx + dir[1];
                Tile tile = map.getTile(nx, ny);
                if (ny >= 0 && ny < 100 && nx >= 0 && nx < 100 &&
                    !tile.getGround().equals(Ground.WATER) && !tile.getGround().equals(Ground.MOSAIC) && tile.getGameObject().getName().equals("empty")) {
                    int tentativeG = gScore[cy][cx] + 1;
                    int dy = Math.abs(parent[cy][cx][0] - cy);
                    int dx = Math.abs(parent[cy][cx][1] - cx);
                    int dy1 = Math.abs(ny - cy);
                    int dx1 = Math.abs(nx - cx);
                    if (dx * dy != dx1 * dy1 || (dx != 0 && dx1 == 0) || (dx1 != 0 && dx == 0)) tentativeG += 10;


                    if (tentativeG < gScore[ny][nx]) {
                        gScore[ny][nx] = tentativeG;
                        parent[ny][nx][0] = cy;
                        parent[ny][nx][1] = cx;
                        int fScore = tentativeG + heuristic(ny, nx, goalY, goalX);
                        openSet.add(new int[]{ny, nx, fScore});
                    }
                }
            }
        }

        if (!found) {
            return Collections.emptyList();
        }

        List<int[]> path = new ArrayList<>();
        int cy = goalY, cx = goalX;
        path.add(new int[]{cx, cy});

        while (cy != startY || cx != startX) {
            int py = parent[cy][cx][0];
            int px = parent[cy][cx][1];
            cy = py;
            cx = px;
            path.add(new int[]{cx, cy});
        }

        Collections.reverse(path);
        return path;
    }

    private static int heuristic(int y, int x, int goalY, int goalX) {
        int dy = Math.abs(y - goalY);
        int dx = Math.abs(x - goalX);

        int turnPenalty = 0;
        if (dy != 0 && dx != 0 && dx != dy) {
            turnPenalty = 1;
        }
        return Math.max(dy, dx) + 10 * turnPenalty;
    }

    public void draw() {
        for (NPC npc : NPC.values()) {
            npc.getSprite().draw(batch);
        }
    }
}
