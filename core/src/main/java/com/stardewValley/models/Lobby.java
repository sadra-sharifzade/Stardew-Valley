package com.stardewValley.models;

import java.util.ArrayList;
import java.util.List;

public class Lobby {
    private String nickName ="";
    private String id;
    private boolean isPrivate = false;
    private boolean isInvisible = false;
    private String password = "";
    private int adminId = 0;
    private ArrayList<Integer> playerIds = new ArrayList<>();
    private transient boolean isJoined = false;
    public Lobby() {}
    public Lobby(String nickName, String id, boolean isPrivate, boolean isInvisible,String password, int adminId) {
        this.nickName = nickName;
        this.id = id;
        this.password = password;
        this.isPrivate = isPrivate;
        this.isInvisible = isInvisible;
        this.adminId = adminId;
    }

    public void setJoined(boolean joined) {isJoined = joined;}

    public boolean isJoined() {return isJoined;}

    public String getPassword() {return password;}
    public String getPlayerIdByIndex(int index) {
        try {
            return playerIds.get(index).toString();
        } catch (Exception e) {
            return "";
        }

    }
    public ArrayList<Integer> getPlayerIds() {return playerIds;}

    public String getNickName() {return nickName;}

    public void setNickName(String nickName) {this.nickName = nickName;}

    public String getId() {return id;}

    public void setId(String id) {this.id = id;}

    public void addPlayerId(int playerId) {playerIds.add(playerId);}

    public boolean isPrivate() {return isPrivate;}

    public void setPrivate(boolean aPrivate) {isPrivate = aPrivate;}

    public boolean isInvisible() {return isInvisible;}

    public void setInvisible(boolean invisible) {isInvisible = invisible;}

    public int getAdminId() {return adminId;}

    public void setAdminId(int adminId) {this.adminId = adminId;}
}
