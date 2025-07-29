package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.models.*;
import com.stardewValley.models.livingThing.NPC;

import java.util.List;
import java.util.*;

import static com.stardewValley.client.views.GameView.batch;
import static com.stardewValley.client.views.GameView.hudStage;

public class NPCController {
    class FlyingGift {
        Sprite gift;
        float destX, destY;

        public FlyingGift(Sprite gift, float destX, float destY) {
            this.gift = gift;
            this.destX = destX;
            this.destY = destY;
        }
    }

    public static Game game;
    public static Player player;
    private List<FlyingGift> gifts = new ArrayList<>();

    public NPCController(Game game, Player player) {
        NPCController.game = game;
        NPCController.player = player;
    }

    public static void updateHour(Game game) {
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
        } else if (game.getDateAndTime().getTime() % 2 == 0) {
            for (NPC npc : NPC.values()) {
                npc.setDestinationPath(findPath(npc.getX(), npc.getY(), npc.getWorkX(), npc.getWorkY(),game));
            }
        } else {
            for (NPC npc : NPC.values()) {
                npc.setDestinationPath(findPath(npc.getX(), npc.getY(), npc.getEtcX(), npc.getEtcY(),game));
            }
        }
    }

    public void update(float delta) {
        for (NPC npc : NPC.values()) {
            npc.update(delta);
        }
        List<FlyingGift> removeGifts = new ArrayList<>();
        float speed = 400 * delta;
        for (FlyingGift gift : gifts) {
            float currentX = gift.gift.getX();
            float currentY = gift.gift.getY();
            float dx = gift.destX - currentX;
            float dy = gift.destY - currentY;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            if (distance < 1f) {
                removeGifts.add(gift);
            }
            float moveX = (dx / distance) * speed;
            float moveY = (dy / distance) * speed;

            if (Math.abs(moveX) > Math.abs(dx)) moveX = dx;
            if (Math.abs(moveY) > Math.abs(dy)) moveY = dy;

            gift.gift.translate(moveX, moveY);
        }
        gifts.removeAll(removeGifts);
    }

    public static List<int[]> findPath(int startX, int startY, int goalX, int goalY,Game game) {
        GameMap map = game.getGameMap();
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
                if (ny >= 0 && ny < 100 && nx >= 0 && nx < 100) {
                    Tile tile = map.getTile(nx, ny);
                    if (!tile.getGround().equals(Ground.WATER) && !tile.getGround().equals(Ground.MOSAIC) &&
                            tile.getGameObject().getName().equals("empty")) {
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
        }

        if (!found) {
            return Collections.emptyList();
        }

        List<int[]> path = new ArrayList<>();
        int cy = goalY, cx = goalX;
        path.add(new int[]

                         {cx, cy});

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
            npc.draw();
        }
        for (FlyingGift gift : gifts) {
            gift.gift.draw(batch);
        }
    }

    public boolean touchedLeft(float x, float y) {
        for (NPC npc : NPC.values()) {
            if (npc.hasMessage() && npc.touched(x, y)) {
                npc.setHasMessage(false);
                Skin skin = GameAssetManager.getInstance().getSkin();
                Window window = new Window(npc.getName(), skin);
                window.pad(20);
                window.add(new Label(npc.getDynamicResponse(String.valueOf(game.getDateAndTime().getTime()),
                                                            game.getDateAndTime().getCurrentSeason().name(),
                                                            game.getCurrentWeather().name(),
                                                            player.getNpcFriendships().get(npc.getName())), skin)).pad(
                        20);
                window.row();
                TextButton no = new TextButton("OK", skin);

                no.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        window.remove();
                    }
                });
                window.add(no).pad(20);
                window.pack();
                player.getNpcFriendships().put(npc.getName(), player.getNpcFriendships().get(npc.getName()) + 20);
                Table container = new Table();
                container.setFillParent(true);
                container.add(window);
                hudStage.addActor(container);
                return true;
            }
        }
        return false;
    }

    public boolean touchedRight(float x, float y) {
        for (NPC npc : NPC.values()) {
            if (npc.touched(x, y)) {
                Skin skin = GameAssetManager.getInstance().getSkin();
                Window window = new Window("Gift " + npc, skin);
                window.pad(20);
                Table inside = new Table();
                ScrollPane scrollPane = new ScrollPane(inside, skin);
                scrollPane.setFadeScrollBars(false);
                showInventoryTab(inside, npc);
                window.add(scrollPane).width(800).height(400).colspan(2).expand().fill().pad(10).row();
                TextButton closeBtn = new TextButton("Close", skin);
                closeBtn.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        window.remove();
                    }
                });
                window.add(closeBtn).colspan(2).padBottom(5);
                Table container = new Table();
                container.setFillParent(true);
                container.add(window);
                hudStage.addActor(container);
                return true;
            }
        }
        return false;
    }

    private void showInventoryTab(Table table, NPC npc) {
        table.clear();
        table.defaults().pad(5).fillX();

        for (GameObject item : player.getInventory().getDaraiy().keySet()) {
            int quantity = player.getInventory().getDaraiy().get(item);
            addInventoryItem(item, quantity, table, npc);
        }

    }

    private void addInventoryItem(GameObject item, int quantity, Table table, NPC npc) {
        Skin skin = GameAssetManager.getInstance().getSkin();
        Table itemRow = new Table();

        Image icon = new Image(new TextureRegionDrawable(new TextureRegion(item.getSprite().getTexture())));
        itemRow.add(icon).size(40).padRight(10);

        itemRow.add(new Label(item.getName(), skin)).width(200).left();
        itemRow.add(new Label("x" + quantity, skin)).width(60).right();

        Texture trashTexture = new Texture(Gdx.files.internal("textures/trash.png"));
        ImageButton removeButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(trashTexture)));
        removeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                player.getInventory().removeFromInventory(item.getName(), 1);
                if (npc.getFavorites().contains(item.getName())) player.increaseNPCFriendship(npc, 200);
                else player.increaseNPCFriendship(npc, 50);
                table.getParent().getParent().remove();
                startAnimation(item, npc, player.getSprite().getX(), player.getSprite().getY());
            }
        });
        itemRow.add(removeButton).size(40);
        TextTooltip tooltip = new TextTooltip(
                item.getName() + "\nValue: " + item.getAmount() + "g",
                skin
        );
        itemRow.addListener(tooltip);

        table.add(itemRow).fillX().row();
    }

    private void startAnimation(GameObject item, NPC npc, float x, float y) {
        Sprite gift = new Sprite(new TextureRegion(item.getSprite().getTexture()));
        gift.setPosition(x + 36, y + 52);
        gift.setSize(50, 50);
        gifts.add(new FlyingGift(gift, npc.getSprite().getX(), npc.getSprite().getY()));
    }
}
