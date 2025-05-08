package models.tools;

import models.*;

public class Hoe extends Tool {
    public Hoe() {
        super(0,0,0,"H","hoe");
    }
    @Override
    public Result use(int direction) {

        if (direction <1 || direction > 9 || direction == 5){
            return new Result(false , "invalid direction!");
        }

        Game game = App.getCurrentGame();
        User user = game.getCurrentPlayer();
        Tile tile = user.getTile(direction);
        Ground ground = tile.getGround();

        if (user.getEnergy()<getEnergy(user)){
            return new Result(false, "you don't have enough energy !");
        }

        //energy decrease anyway
        user.increaseEnergy(-getEnergy(user));

        //should be simple ground and outside of buildings
        if (tile.getGameObject()!=null || !ground.getRepresentation().equals("SO")){
            return new Result(false , "it works on simple ground only!");
        }


        tile.setGround(Ground.PLOWED_SOIL);
        return new Result(true , "simple ground changed to plowed ground.");

    }


    @Override
    public Result upgrade() {
        //TODO needs ahangary and inventory
        return null;
    }

    @Override
    public int getEnergy(User user) {
        int energyCost=0;
        if (toolLevel == ToolLevel.BASIC){
            energyCost=5;
        } else if (toolLevel == ToolLevel.COPPER) {
            energyCost = 4;
        }
        else if (toolLevel == ToolLevel.IRON) {
            energyCost = 3;
        }else if (toolLevel == ToolLevel.GOLD) {
            energyCost = 2;
        }else if (toolLevel == ToolLevel.IRIDIUM) {
            energyCost = 1;
        }

        if (user.getFarmExperience() == 4){
            energyCost-=1;
        }
        return energyCost;
    }

}
