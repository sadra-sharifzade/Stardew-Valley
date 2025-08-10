package com.stardewValley.models.commands.clientCommands;

import com.stardewValley.models.commands.Command;

public class RegisterUser extends Command {
    public int id;
    public String username;
    public String passwordSalt;
    public String passwordHash;
    public String nickname;
    public String email;
    public boolean isMale;
    public int securityQuestionIndex;
    public String securityQuestionAnswer;
    public String avatarPath;
    public String gameIds;
    public int maxMoney;
    public int gamesPlayed;

    public RegisterUser() {}

    public RegisterUser(int id, String username, String passwordSalt, String passwordHash, String nickname,
                        String email, boolean isMale, int securityQuestionIndex, String securityQuestionAnswer) {
        this.id = id;
        this.username = username;
        this.passwordSalt = passwordSalt;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        this.email = email;
        this.isMale = isMale;
        this.securityQuestionIndex = securityQuestionIndex;
        this.securityQuestionAnswer = securityQuestionAnswer;
    }

    public RegisterUser(int id, String username, String passwordSalt, String passwordHash, String nickname,
                        String email, boolean isMale, int securityQuestionIndex, String securityQuestionAnswer,
                        String avatarPath, String gameIds,int maxMoney,int gamesPlayed) {
        this.id = id;
        this.username = username;
        this.passwordSalt = passwordSalt;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        this.email = email;
        this.isMale = isMale;
        this.securityQuestionIndex = securityQuestionIndex;
        this.securityQuestionAnswer = securityQuestionAnswer;
        this.avatarPath = avatarPath;
        this.gameIds = gameIds;
        this.maxMoney = maxMoney;
        this.gamesPlayed = gamesPlayed;
    }

}
