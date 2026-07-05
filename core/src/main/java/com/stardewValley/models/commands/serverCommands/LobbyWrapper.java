package com.stardewValley.models.commands.serverCommands;

import com.stardewValley.models.Lobby;
import com.stardewValley.server.MainServer;

public class LobbyWrapper {
    private String nickName ="";
    private String id;
    private boolean isPrivate = false;
    private boolean isInvisible = false;
    private String password = "";
    private String adminNickname;
    private String playerNicknames;
    public LobbyWrapper() {}
    public LobbyWrapper(Lobby lobby) {
        nickName = lobby.getNickName();
        id = lobby.getId();
        isPrivate = lobby.isPrivate();
        isInvisible = lobby.isInvisible();
        password = lobby.getPassword();
        adminNickname = MainServer.getUserById(lobby.getAdminId()).getNickName();
        StringBuilder sb = new StringBuilder();
        for (Integer i : lobby.getPlayerIds()) {
            sb.append(MainServer.getUserById(i).getNickName()+",");
        }
        if(!sb.isEmpty())sb.deleteCharAt(sb.length()-1);
        playerNicknames = sb.toString();
    }

    public String getNickName() {return nickName;}

    public void setNickName(String nickName) {this.nickName = nickName;}

    public String getId() {return id;}

    public void setId(String id) {this.id = id;}

    public boolean isPrivate() {return isPrivate;}

    public void setPrivate(boolean aPrivate) {isPrivate = aPrivate;}

    public boolean isInvisible() {return isInvisible;}

    public void setInvisible(boolean invisible) {isInvisible = invisible;}

    public String getPassword() {return password;}

    public void setPassword(String password) {this.password = password;}
    public String getAdminNickname() {return adminNickname;}
    public void setAdminNickname(String adminNickname) {this.adminNickname = adminNickname;}
    public String getPlayerNicknames() {return playerNicknames;}


}
