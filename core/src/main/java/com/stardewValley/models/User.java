package com.stardewValley.models;

import com.stardewValley.util.PasswordUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class User {
    private int securityQuestionId;
    private String securityQuestionAnswer;
    private String username;
    private String passwordHash;
    private String passwordSalt;
    private String nickName;
    private String email;
    private boolean isMale;
    private int id;
    private boolean isLoggedIn;
    private int maxMoney;
    private int gamesPlayed;
    private transient Lobby currentLobby = new Lobby();
    private List<Integer> gameIds = new ArrayList<>();
    private String avatarPath = "assets/textures/avatars/1.png";

    public User(int id, String username, String passwordHash, String passwordSalt, String nickname, String email, boolean isMale, int securityQuestionIndex, String securityQuestionAnswer, String path,String gameIds,int maxMoney, int gamesPlayed) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.nickName = nickname;
        this.email = email;
        this.isMale = isMale;
        this.securityQuestionId = securityQuestionIndex;
        this.securityQuestionAnswer = securityQuestionAnswer;
        avatarPath = path;
        this.gameIds = new  ArrayList<>();
        setGameIds(gameIds);
        this.maxMoney = maxMoney;
        this.gamesPlayed = gamesPlayed;
    }

    public void addGameId(int gameId) {gameIds.add(gameId);}
    public List<Integer> getGameIds() {return gameIds;}
    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }
    public User(){}
    public User(int id,String username, String passwordHash,String passwordSalt, String nickName, String email, boolean isMale,
                int questionId, String answer) {
        this.id = id;
        this.username = username;
        this.passwordSalt = passwordSalt;
        this.passwordHash = passwordHash;
        this.nickName = nickName;
        this.email = email;
        this.isMale = isMale;
        this.securityQuestionId = questionId;
        this.securityQuestionAnswer = answer;
    }
    public Map.Entry<Integer, String> getQuestion() {return Map.entry(this.securityQuestionId, this.securityQuestionAnswer);}
    public String getUsername() {return username;}

    public void setUsername(String username) {this.username = username;}

    public void setPassword(String password) {
        this.passwordSalt = PasswordUtil.generateSalt();
        this.passwordHash = PasswordUtil.hashPassword(password, passwordSalt);
    }

    public int getSecurityQuestionId() {return securityQuestionId;}

    public String getSecurityQuestionAnswer() {return securityQuestionAnswer;}

    public String getPasswordHash() {return passwordHash;}

    public void setPasswordHash(String passwordHash) {this.passwordHash = passwordHash;}

    public String getPasswordSalt() {return passwordSalt;}

    public void setPasswordSalt(String passwordSalt) {this.passwordSalt = passwordSalt;}

    public Lobby getCurrentLobby() {return currentLobby;}

    public void setCurrentLobby(Lobby currentLobby) {this.currentLobby = currentLobby;}



    public String getNickName() {return nickName;}

    public void setNickName(String nickName) {this.nickName = nickName;}

    public String getEmail() {return email;}

    public void setEmail(String email) {this.email = email;}

    public boolean isMale() {return isMale;}

    public void setMale(boolean male) {isMale = male;}

    public int getId() {return id;}

    public void setId(int id) {this.id = id;}
    public boolean isLoggedIn() {return isLoggedIn;}

    public void setLoggedIn(boolean loggedIn) {isLoggedIn = loggedIn;}

    public int getMaxMoney() {return maxMoney;}

    public void setMaxMoney(int maxMoney) {this.maxMoney = maxMoney;}

    public int getGamesPlayed() {return gamesPlayed;}

    public void setGamesPlayed(int gamesPlayed) {this.gamesPlayed = gamesPlayed;}
    @Override
    public int hashCode() {
        return username.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof User && ((User) o).username.equals(this.username);
    }
    public boolean checkPassword(String oldPassword) {
        return PasswordUtil.hashPassword(oldPassword, passwordSalt).equals(passwordHash);
    }

    public void setGameIds(String gameIds) {
        this.gameIds.clear();
        if(!gameIds.isEmpty()){
            for (String gameId : gameIds.split(",")) {
                this.gameIds.add(Integer.parseInt(gameId));
            }
        }
    }
    public String getGameIdsString() {
        StringBuilder builder = new StringBuilder();
        for (int i : gameIds) {
            builder.append(i);
            builder.append(",");
        }
        if(!builder.isEmpty())builder.deleteCharAt(builder.length()-1);
        return builder.toString();
    }
}
